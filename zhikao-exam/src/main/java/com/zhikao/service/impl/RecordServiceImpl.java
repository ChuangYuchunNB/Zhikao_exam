package com.zhikao.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.zhikao.common.BusinessException;
import com.zhikao.common.PageResult;
import com.zhikao.dao.ExamBehaviorDao;
import com.zhikao.dao.ExamDao;
import com.zhikao.dao.ExamQuestionDao;
import com.zhikao.dao.ExamRecordDao;
import com.zhikao.dao.impl.ExamBehaviorDaoImpl;
import com.zhikao.dao.impl.ExamDaoImpl;
import com.zhikao.dao.impl.ExamQuestionDaoImpl;
import com.zhikao.dao.impl.ExamRecordDaoImpl;
import com.zhikao.entity.Exam;
import com.zhikao.entity.ExamBehavior;
import com.zhikao.entity.ExamRecord;
import com.zhikao.entity.Question;
import com.zhikao.service.NotificationService;
import com.zhikao.service.RecordService;
import com.zhikao.util.JsonUtil;
import com.zhikao.util.MyBatisUtil;
import com.zhikao.util.WebUtil;
import org.apache.ibatis.session.SqlSession;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

/**
 * 答卷与考务核心业务实现。
 * 关键设计：
 * 1. 交卷判分在同一个 MyBatis 手动事务内完成：更新答卷、客观题判分、错题本入库；
 * 2. 行为风控在服务端计算风险等级，切屏次数超过上限时由服务端强制交卷，防止前端绕过；
 * 3. 主观题（简答题）交卷后进入“待阅卷”，由教师阅卷后结算总分与及格状态。
 */
public class RecordServiceImpl implements RecordService {

    private static final String R_NS = "com.zhikao.dao.ExamRecordDao";
    private static final String EQ_NS = "com.zhikao.dao.ExamQuestionDao";
    private static final String WQ_NS = "com.zhikao.dao.WrongQuestionDao";

    private static final List<String> BEHAVIOR_TYPES = Arrays.asList("SWITCH", "BLUR", "PASTE", "COPY", "CONTEXT");

    private final ExamDao examDao = new ExamDaoImpl();
    private final ExamRecordDao recordDao = new ExamRecordDaoImpl();
    private final ExamQuestionDao examQuestionDao = new ExamQuestionDaoImpl();
    private final ExamBehaviorDao behaviorDao = new ExamBehaviorDaoImpl();
    private final NotificationService notificationService = new NotificationServiceImpl();

    @Override
    public ExamRecord startExam(Integer examId, Integer userId) {
        if (examId == null || userId == null) {
            throw new BusinessException("参数错误");
        }
        Exam exam = examDao.findById(examId);
        if (exam == null) {
            throw new BusinessException("考试不存在");
        }
        if (exam.getStatus() == null || exam.getStatus() != 1) {
            throw new BusinessException("该考试未发布或已结束");
        }
        Date now = new Date();
        SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        if (exam.getStartTime().after(now)) {
            throw new BusinessException("考试尚未开始，开考时间为 " + fmt.format(exam.getStartTime()));
        }
        if (exam.getEndTime().before(now)) {
            throw new BusinessException("考试已截止，无法参加");
        }
        ExamRecord exist = recordDao.findByExamAndUser(examId, userId);
        if (exist != null) {
            if (exist.getStatus() == null || exist.getStatus() != 0) {
                throw new BusinessException("你已提交过该考试，不能重复作答");
            }
            if (remainingSeconds(exist) <= 0) {
                submitInternal(exist.getId(), exist.getAnswersJson(), true);
                throw new BusinessException("本次考试已超时，系统已自动交卷，请前往“我的考试”查看成绩");
            }
            return exist;
        }
        ExamRecord record = new ExamRecord();
        record.setExamId(examId);
        record.setUserId(userId);
        record.setStartTime(now);
        record.setAnswersJson("{}");
        recordDao.insert(record);
        return recordDao.findById(record.getId());
    }

    @Override
    public ExamRecord getRecord(Integer recordId) {
        return recordId == null ? null : recordDao.findById(recordId);
    }

    @Override
    public ExamRecord getRecordByExam(Integer examId, Integer userId) {
        if (examId == null || userId == null) {
            return null;
        }
        return recordDao.findByExamAndUser(examId, userId);
    }

    @Override
    public ExamRecord getOwnedRecord(Integer recordId, Integer userId, boolean admin) {
        ExamRecord record = recordId == null ? null : recordDao.findById(recordId);
        if (record == null) {
            throw new BusinessException("答卷不存在或已被删除");
        }
        if (!admin && (userId == null || !userId.equals(record.getUserId()))) {
            throw new BusinessException("无权查看他人的答卷");
        }
        return record;
    }

    @Override
    public long remainingSeconds(ExamRecord record) {
        if (record == null || record.getStartTime() == null || record.getDurationMin() == null) {
            return 0;
        }
        long deadline = record.getStartTime().getTime() + record.getDurationMin() * 60000L;
        if (record.getEndTime() != null) {
            deadline = Math.min(deadline, record.getEndTime().getTime());
        }
        return Math.max((deadline - System.currentTimeMillis()) / 1000, 0);
    }

    @Override
    public List<Question> buildPaperQuestions(ExamRecord record) {
        List<Question> questions = examQuestionDao.findQuestionsByExam(record.getExamId());
        Map<Integer, String> answers = parseAnswers(record.getAnswersJson());
        for (Question q : questions) {
            q.setAnswer(null);
            q.setAnalysis(null);
            q.setStudentAnswer(answers.get(q.getId()));
        }
        return questions;
    }

    @Override
    public List<Question> buildResultQuestions(ExamRecord record) {
        List<Question> questions = examQuestionDao.findQuestionsByExam(record.getExamId());
        Map<Integer, String> answers = parseAnswers(record.getAnswersJson());
        for (Question q : questions) {
            String studentAnswer = answers.get(q.getId());
            q.setStudentAnswer(studentAnswer);
            if (q.getType() != null && q.getType() != 5) {
                String normalized = normalizeAnswer(studentAnswer, q.getType());
                q.setCorrect(isObjectiveCorrect(q, normalized));
            }
        }
        return questions;
    }

    @Override
    public void saveAnswers(Integer recordId, Integer userId, String answersJson) {
        ExamRecord record = getOwnedRecord(recordId, userId, false);
        if (record.getStatus() == null || record.getStatus() != 0) {
            throw new BusinessException("答卷已提交，无法继续作答");
        }
        String clean = sanitizeAnswers(answersJson);
        if (remainingSeconds(record) <= 0) {
            submitInternal(recordId, clean, true);
            throw new BusinessException("考试时间已到，系统已自动交卷");
        }
        recordDao.updateAnswers(recordId, clean);
    }

    @Override
    public Map<String, Object> reportBehavior(Integer recordId, Integer userId, String type, String detail, int awaySeconds) {
        ExamRecord record = getOwnedRecord(recordId, userId, false);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("recordId", recordId);
        int switchCount = record.getSwitchCount() == null ? 0 : record.getSwitchCount();
        int limit = record.getSwitchLimit() == null ? 3 : record.getSwitchLimit();
        if (record.getStatus() == null || record.getStatus() != 0) {
            data.put("closed", true);
            data.put("autoSubmitted", false);
            data.put("switchCount", switchCount);
            data.put("switchLimit", limit);
            data.put("riskLevel", record.getRiskLevel());
            return data;
        }
        String behaviorType = WebUtil.trim(type).toUpperCase();
        if (!BEHAVIOR_TYPES.contains(behaviorType)) {
            throw new BusinessException("不支持的行为类型");
        }
        String text = WebUtil.trim(detail);
        if (text.isEmpty()) {
            text = defaultDetail(behaviorType);
        }
        if (text.length() > 200) {
            text = text.substring(0, 200);
        }
        ExamBehavior behavior = new ExamBehavior();
        behavior.setRecordId(recordId);
        behavior.setBehaviorType(behaviorType);
        behavior.setDetail(text);
        behaviorDao.insert(behavior);

        if ("SWITCH".equals(behaviorType)) {
            switchCount++;
        }
        int away = Math.max(record.getAwaySeconds() == null ? 0 : record.getAwaySeconds(), Math.max(awaySeconds, 0));
        if (away > 86400) {
            away = 86400;
        }
        int behaviorCount = (record.getBehaviorCount() == null ? 0 : record.getBehaviorCount()) + 1;
        int abnormal = record.getAbnormal() != null && record.getAbnormal() == 1 ? 1 : 0;
        String risk;
        if (switchCount > limit) {
            risk = "HIGH";
            abnormal = 1;
        } else if (switchCount >= 1 || behaviorCount >= 2) {
            risk = "WARN";
        } else {
            risk = "NORMAL";
        }
        recordDao.updateBehavior(recordId, switchCount, away, risk, abnormal);

        boolean auto = switchCount > limit;
        if (auto) {
            submitInternal(recordId, record.getAnswersJson(), true);
        }
        data.put("closed", false);
        data.put("autoSubmitted", auto);
        data.put("switchCount", switchCount);
        data.put("switchLimit", limit);
        data.put("riskLevel", risk);
        if (auto) {
            data.put("msg", "切屏次数已超过上限（" + limit + " 次），系统已自动交卷");
        }
        return data;
    }

    @Override
    public ExamRecord submitExam(Integer recordId, Integer userId, String answersJson, boolean auto) {
        ExamRecord record = getOwnedRecord(recordId, userId, false);
        if (record.getStatus() == null || record.getStatus() != 0) {
            return record;
        }
        String json = WebUtil.isBlank(answersJson) ? record.getAnswersJson() : answersJson;
        boolean expired = remainingSeconds(record) <= 0;
        submitInternal(recordId, json, auto || expired);
        return recordDao.findById(recordId);
    }

    /**
     * 交卷核心：事务内完成客观题判分、错题收录、答卷状态流转与通知。
     */
    private void submitInternal(Integer recordId, String answersJson, boolean auto) {
        ExamRecord updated;
        boolean pending;
        String examTitle;
        try (SqlSession session = MyBatisUtil.openSession(false)) {
            try {
                ExamRecord db = session.selectOne(R_NS + ".findById", recordId);
                if (db == null || db.getStatus() == null || db.getStatus() != 0) {
                    session.rollback();
                    return;
                }
                List<Question> questions = session.selectList(EQ_NS + ".findQuestionsByExam", db.getExamId());
                Map<Integer, String> answers = parseAnswers(answersJson != null ? answersJson : db.getAnswersJson());
                BigDecimal objective = BigDecimal.ZERO;
                boolean hasSubjective = false;
                for (Question q : questions) {
                    String normalized = normalizeAnswer(answers.get(q.getId()), q.getType());
                    if (normalized.isEmpty()) {
                        answers.remove(q.getId());
                        continue;
                    }
                    answers.put(q.getId(), normalized);
                    if (q.getType() != null && q.getType() == 5) {
                        hasSubjective = true;
                        continue;
                    }
                    if (isObjectiveCorrect(q, normalized)) {
                        objective = objective.add(q.getScore());
                    } else {
                        // 客观题答错，自动收录进错题本（存在则答错次数 +1）
                        Map<String, Object> wrong = new HashMap<>();
                        wrong.put("userId", db.getUserId());
                        wrong.put("questionId", q.getId());
                        wrong.put("examId", db.getExamId());
                        session.insert(WQ_NS + ".upsert", wrong);
                    }
                }
                objective = objective.setScale(1, RoundingMode.HALF_UP);
                db.setSubmitTime(new Date());
                db.setAnswersJson(serializeAnswers(answers));
                db.setObjectiveScore(objective);
                db.setSubjectiveScore(BigDecimal.ZERO.setScale(1));
                db.setAutoSubmitted(auto ? 1 : 0);
                if (hasSubjective) {
                    db.setStatus(1);
                    db.setTotalScore(objective);
                    db.setPassed(0);
                } else {
                    db.setStatus(2);
                    db.setTotalScore(objective);
                    BigDecimal pass = db.getPassScore() == null ? new BigDecimal("60") : db.getPassScore();
                    db.setPassed(objective.compareTo(pass) >= 0 ? 1 : 0);
                }
                int rows = session.update(R_NS + ".updateSubmit", db);
                if (rows == 0) {
                    session.rollback();
                    return;
                }
                session.commit();
                updated = db;
                pending = hasSubjective;
                examTitle = db.getExamTitle();
            } catch (RuntimeException e) {
                session.rollback();
                throw e;
            }
        }
        try {
            if (pending) {
                notificationService.push(updated.getUserId(), "试卷已提交：" + examTitle,
                        "你的《" + examTitle + "》答卷已提交，客观题得分 " + updated.getObjectiveScore()
                                + " 分，含主观题待教师阅卷，阅卷完成后将再次通知你。",
                        "GRADE", "/exam/result?id=" + updated.getId());
            } else {
                notificationService.push(updated.getUserId(), "成绩通知：" + examTitle,
                        "你的《" + examTitle + "》已完成阅卷，总分 " + updated.getTotalScore() + " 分，"
                                + (updated.getPassed() != null && updated.getPassed() == 1 ? "已通过。" : "未达到及格线。"),
                        "GRADE", "/exam/result?id=" + updated.getId());
            }
        } catch (Exception ignored) {
            // 站内消息推送失败不影响交卷结果
        }
    }

    @Override
    public void grade(Integer recordId, Map<Integer, BigDecimal> subjectiveScores) {
        ExamRecord record = recordId == null ? null : recordDao.findById(recordId);
        if (record == null) {
            throw new BusinessException("答卷不存在");
        }
        if (record.getStatus() == null || record.getStatus() != 1) {
            throw new BusinessException("该答卷不在待阅卷状态，无需重复阅卷");
        }
        List<Question> questions = examQuestionDao.findQuestionsByExam(record.getExamId());
        BigDecimal subjective = BigDecimal.ZERO;
        for (Question q : questions) {
            if (q.getType() == null || q.getType() != 5) {
                continue;
            }
            BigDecimal sc = subjectiveScores == null ? null : subjectiveScores.get(q.getId());
            if (sc == null) {
                sc = BigDecimal.ZERO;
            }
            if (sc.compareTo(BigDecimal.ZERO) < 0 || sc.compareTo(q.getScore()) > 0) {
                throw new BusinessException("主观题得分需在 0~" + q.getScore() + " 分之间");
            }
            subjective = subjective.add(sc);
        }
        subjective = subjective.setScale(1, RoundingMode.HALF_UP);
        BigDecimal objective = record.getObjectiveScore() == null ? BigDecimal.ZERO : record.getObjectiveScore();
        BigDecimal total = objective.add(subjective).setScale(1, RoundingMode.HALF_UP);
        BigDecimal pass = record.getPassScore() == null ? new BigDecimal("60") : record.getPassScore();
        record.setSubjectiveScore(subjective);
        record.setTotalScore(total);
        record.setPassed(total.compareTo(pass) >= 0 ? 1 : 0);
        if (recordDao.updateGrade(record) == 0) {
            throw new BusinessException("阅卷失败，该答卷可能已被其他教师批改");
        }
        try {
            notificationService.push(record.getUserId(), "成绩通知：" + record.getExamTitle(),
                    "你的《" + record.getExamTitle() + "》已完成阅卷，总分 " + total + " 分，"
                            + (record.getPassed() == 1 ? "已通过。" : "未达到及格线。"),
                    "GRADE", "/exam/result?id=" + recordId);
        } catch (Exception ignored) {
            // 通知失败不影响阅卷结果
        }
    }

    @Override
    public PageResult<ExamRecord> findMyRecords(Integer userId, int pageNum) {
        int page = Math.max(pageNum, 1);
        int size = 6;
        int total = recordDao.count(null, null, null, null, userId);
        List<ExamRecord> list = recordDao.findPage(null, null, null, null, userId, (page - 1) * size, size);
        return new PageResult<>(list, total, page, size);
    }

    @Override
    public PageResult<ExamRecord> findPage(Integer examId, Integer status, String riskLevel, String keyword, Integer userId, int pageNum, int pageSize) {
        int page = Math.max(pageNum, 1);
        int size = Math.max(pageSize, 1);
        String kw = WebUtil.trim(keyword);
        String risk = WebUtil.trim(riskLevel);
        int total = recordDao.count(examId, status, risk.isEmpty() ? null : risk, kw.isEmpty() ? null : kw, userId);
        List<ExamRecord> list = recordDao.findPage(examId, status, risk.isEmpty() ? null : risk, kw.isEmpty() ? null : kw, userId, (page - 1) * size, size);
        return new PageResult<>(list, total, page, size);
    }

    @Override
    public List<ExamBehavior> listBehaviors(Integer recordId) {
        return behaviorDao.findByRecordId(recordId);
    }

    @Override
    public List<ExamBehavior> recentBehaviors(String riskLevel, String keyword, int limit) {
        String risk = WebUtil.trim(riskLevel);
        String kw = WebUtil.trim(keyword);
        return behaviorDao.findRecent(risk.isEmpty() ? null : risk, kw.isEmpty() ? null : kw, Math.max(limit, 1));
    }

    @Override
    public List<ExamRecord> findInProgress() {
        return recordDao.findInProgress();
    }

    @Override
    public void finishExamRecords(Integer examId) {
        for (ExamRecord record : recordDao.findInProgress()) {
            if (record.getExamId() != null && record.getExamId().equals(examId)) {
                submitInternal(record.getId(), record.getAnswersJson(), true);
            }
        }
    }

    @Override
    public void syncExpired() {
        for (ExamRecord record : recordDao.findInProgress()) {
            if (remainingSeconds(record) <= 0) {
                submitInternal(record.getId(), record.getAnswersJson(), true);
            }
        }
    }

    // ==================== 内部辅助方法 ====================

    private String defaultDetail(String type) {
        switch (type) {
            case "SWITCH": return "答题过程中切换到其他标签页或窗口";
            case "BLUR": return "浏览器窗口失去焦点";
            case "PASTE": return "尝试粘贴外部文本";
            case "COPY": return "尝试复制题目内容";
            case "CONTEXT": return "尝试使用鼠标右键菜单";
            default: return "异常操作";
        }
    }

    /** 解析作答 JSON 为 题目ID -> 作答内容 */
    private Map<Integer, String> parseAnswers(String json) {
        Map<Integer, String> map = new LinkedHashMap<>();
        if (WebUtil.isBlank(json)) {
            return map;
        }
        try {
            Map<String, Object> raw = JsonUtil.mapper().readValue(json, new TypeReference<Map<String, Object>>() { });
            for (Map.Entry<String, Object> entry : raw.entrySet()) {
                Integer qid = WebUtil.parseInt(entry.getKey(), null);
                if (qid == null || entry.getValue() == null) {
                    continue;
                }
                String val = String.valueOf(entry.getValue()).trim();
                if (val.isEmpty()) {
                    continue;
                }
                if (val.length() > 2000) {
                    val = val.substring(0, 2000);
                }
                map.put(qid, val);
            }
        } catch (Exception ignored) {
            // 非法 JSON 视为未作答
        }
        return map;
    }

    /** 校验并规范化前端提交的作答 JSON，防止超长或非法数据入库 */
    private String sanitizeAnswers(String answersJson) {
        if (WebUtil.isBlank(answersJson)) {
            return "{}";
        }
        if (answersJson.length() > 100000) {
            throw new BusinessException("作答数据过大，保存失败");
        }
        Map<String, String> clean = new LinkedHashMap<>();
        try {
            Map<String, Object> raw = JsonUtil.mapper().readValue(answersJson, new TypeReference<Map<String, Object>>() { });
            for (Map.Entry<String, Object> entry : raw.entrySet()) {
                Integer qid = WebUtil.parseInt(entry.getKey(), null);
                if (qid == null || entry.getValue() == null) {
                    continue;
                }
                String val = String.valueOf(entry.getValue()).trim();
                if (val.isEmpty()) {
                    continue;
                }
                if (val.length() > 2000) {
                    val = val.substring(0, 2000);
                }
                clean.put(String.valueOf(qid), val);
            }
            return JsonUtil.mapper().writeValueAsString(clean);
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new BusinessException("作答数据格式不正确");
        }
    }

    private String serializeAnswers(Map<Integer, String> answers) {
        Map<String, String> map = new LinkedHashMap<>();
        for (Map.Entry<Integer, String> entry : answers.entrySet()) {
            map.put(String.valueOf(entry.getKey()), entry.getValue());
        }
        try {
            return JsonUtil.mapper().writeValueAsString(map);
        } catch (Exception e) {
            return "{}";
        }
    }

    /** 按题型规范化作答：单选转大写、多选去重排序、填空压缩空白 */
    private String normalizeAnswer(String raw, Integer type) {
        if (raw == null) {
            return "";
        }
        String value = raw.trim();
        if (value.isEmpty()) {
            return "";
        }
        if (type == null) {
            return value;
        }
        switch (type) {
            case 1:
                return value.toUpperCase();
            case 2:
                TreeSet<Character> letters = new TreeSet<>();
                for (char c : value.toUpperCase().toCharArray()) {
                    if (c >= 'A' && c <= 'H') {
                        letters.add(c);
                    }
                }
                StringBuilder sb = new StringBuilder();
                for (Character c : letters) {
                    sb.append(c);
                }
                return sb.toString();
            case 4:
                return value.replaceAll("\\s+", " ");
            default:
                return value;
        }
    }

    /** 客观题判分：单选/判断忽略大小写精确匹配，多选集合完全一致，填空忽略大小写与空白 */
    private boolean isObjectiveCorrect(Question q, String normalized) {
        if (normalized == null || normalized.isEmpty() || q.getAnswer() == null) {
            return false;
        }
        int type = q.getType() == null ? 0 : q.getType();
        String standard = q.getAnswer().trim();
        if (type == 1 || type == 3) {
            return normalized.equalsIgnoreCase(standard);
        }
        if (type == 2) {
            return normalized.equalsIgnoreCase(standard.toUpperCase());
        }
        if (type == 4) {
            return normalized.replaceAll("\\s+", "").equalsIgnoreCase(standard.replaceAll("\\s+", ""));
        }
        return false;
    }
}
