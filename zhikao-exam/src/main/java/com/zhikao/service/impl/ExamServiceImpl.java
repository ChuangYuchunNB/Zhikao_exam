package com.zhikao.service.impl;

import com.zhikao.common.BusinessException;
import com.zhikao.common.PageResult;
import com.zhikao.dao.ExamDao;
import com.zhikao.dao.ExamQuestionDao;
import com.zhikao.dao.QuestionDao;
import com.zhikao.dao.SubjectDao;
import com.zhikao.dao.impl.ExamDaoImpl;
import com.zhikao.dao.impl.ExamQuestionDaoImpl;
import com.zhikao.dao.impl.QuestionDaoImpl;
import com.zhikao.dao.impl.SubjectDaoImpl;
import com.zhikao.entity.Exam;
import com.zhikao.entity.ExamQuestion;
import com.zhikao.entity.Question;
import com.zhikao.service.ExamService;
import com.zhikao.service.NotificationService;
import com.zhikao.service.RecordService;
import com.zhikao.util.MyBatisUtil;
import com.zhikao.util.WebUtil;
import org.apache.ibatis.session.SqlSession;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 考试业务实现：考试状态机为 草稿(0) -> 已发布(1) -> 已结束(2)。
 * 组卷保存与发布提醒均在此完成，组卷采用手动选题 + 随机抽题（前端）两种方式。
 */
public class ExamServiceImpl implements ExamService {

    private static final String E_NS = "com.zhikao.dao.ExamDao";
    private static final String EQ_NS = "com.zhikao.dao.ExamQuestionDao";

    private final ExamDao examDao = new ExamDaoImpl();
    private final ExamQuestionDao examQuestionDao = new ExamQuestionDaoImpl();
    private final QuestionDao questionDao = new QuestionDaoImpl();
    private final SubjectDao subjectDao = new SubjectDaoImpl();
    private final NotificationService notificationService = new NotificationServiceImpl();
    private final RecordService recordService = new RecordServiceImpl();

    @Override
    public PageResult<Exam> findPage(String keyword, Integer subjectId, Integer status, int pageNum, int pageSize) {
        int page = Math.max(pageNum, 1);
        int size = Math.max(pageSize, 1);
        String kw = WebUtil.trim(keyword);
        int total = examDao.count(kw.isEmpty() ? null : kw, subjectId, status);
        List<Exam> list = examDao.findPage(kw.isEmpty() ? null : kw, subjectId, status, (page - 1) * size, size);
        for (Exam e : list) {
            e.setState(stateOf(e));
        }
        return new PageResult<>(list, total, page, size);
    }

    @Override
    public Exam getById(Integer id) {
        Exam exam = id == null ? null : examDao.findById(id);
        if (exam != null) {
            exam.setState(stateOf(exam));
        }
        return exam;
    }

    @Override
    public void save(Exam exam, List<Integer> questionIds, Map<Integer, BigDecimal> scoreMap) {
        if (exam == null) {
            throw new BusinessException("考试信息不能为空");
        }
        String title = WebUtil.trim(exam.getTitle());
        if (title.length() < 4 || title.length() > 100) {
            throw new BusinessException("考试名称需为 4~100 个字符");
        }
        if (exam.getSubjectId() == null || subjectDao.findById(exam.getSubjectId()) == null) {
            throw new BusinessException("请选择所属科目");
        }
        if (exam.getStartTime() == null || exam.getEndTime() == null) {
            throw new BusinessException("请设置开考时间与结束时间");
        }
        if (!exam.getEndTime().after(exam.getStartTime())) {
            throw new BusinessException("结束时间必须晚于开考时间");
        }
        if (exam.getDurationMin() == null || exam.getDurationMin() < 5 || exam.getDurationMin() > 300) {
            throw new BusinessException("考试时长需在 5~300 分钟之间");
        }
        if (exam.getSwitchLimit() == null || exam.getSwitchLimit() < 0 || exam.getSwitchLimit() > 20) {
            throw new BusinessException("允许切屏次数需在 0~20 之间");
        }
        String desc = WebUtil.trim(exam.getDescription());
        if (desc.length() > 500) {
            throw new BusinessException("考试说明不能超过 500 个字符");
        }
        if (exam.getId() != null) {
            Exam db = examDao.findById(exam.getId());
            if (db == null) {
                throw new BusinessException("考试不存在或已被删除");
            }
            if (db.getStatus() == null || db.getStatus() != 0) {
                throw new BusinessException("只有草稿状态的考试可以修改，已发布的考试请先结束");
            }
        }
        if (questionIds == null || questionIds.isEmpty()) {
            throw new BusinessException("请至少选择一道题目组卷");
        }
        Set<Integer> distinct = new LinkedHashSet<>(questionIds);
        if (distinct.size() != questionIds.size()) {
            throw new BusinessException("组卷题目中存在重复题目");
        }
        List<ExamQuestion> relations = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        int order = 1;
        for (Integer qid : questionIds) {
            Question q = questionDao.findById(qid);
            if (q == null) {
                throw new BusinessException("所选题目不存在（题目ID：" + qid + "）");
            }
            BigDecimal sc = scoreMap == null ? null : scoreMap.get(qid);
            if (sc == null || sc.compareTo(BigDecimal.ZERO) <= 0 || sc.compareTo(new BigDecimal("100")) > 0) {
                throw new BusinessException("题目分值需在 0~100 之间");
            }
            total = total.add(sc);
            relations.add(new ExamQuestion(exam.getId(), qid, sc, order++));
        }
        if (exam.getPassScore() == null || exam.getPassScore().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("请设置大于 0 的及格分");
        }
        if (exam.getPassScore().compareTo(total) > 0) {
            throw new BusinessException("及格分不能高于试卷总分（当前总分 " + total + " 分）");
        }
        exam.setId(exam.getId());
        exam.setTitle(title);
        exam.setDescription(desc.isEmpty() ? null : desc);
        exam.setTotalScore(total);
        exam.setStatus(0);
        exam.setShowAnswer(exam.getShowAnswer() != null && exam.getShowAnswer() == 0 ? 0 : 1);

        try (SqlSession session = MyBatisUtil.openSession(false)) {
            try {
                if (exam.getId() == null) {
                    session.insert(E_NS + ".insert", exam);
                } else {
                    session.update(E_NS + ".update", exam);
                }
                session.delete(EQ_NS + ".deleteByExam", exam.getId());
                for (ExamQuestion relation : relations) {
                    relation.setExamId(exam.getId());
                }
                Map<String, Object> params = new HashMap<>();
                params.put("list", relations);
                session.insert(EQ_NS + ".batchInsert", params);
                session.commit();
            } catch (RuntimeException e) {
                session.rollback();
                throw e;
            }
        }
    }

    @Override
    public List<Question> getQuestions(Integer examId) {
        return examQuestionDao.findQuestionsByExam(examId);
    }

    @Override
    public void publish(Integer examId) {
        Exam exam = examDao.findById(examId);
        if (exam == null) {
            throw new BusinessException("考试不存在");
        }
        if (exam.getStatus() == null || exam.getStatus() != 0) {
            throw new BusinessException("只有草稿状态的考试可以发布");
        }
        if (exam.getEndTime() == null || exam.getEndTime().before(new Date())) {
            throw new BusinessException("考试结束时间早于当前时间，请先调整考试时间");
        }
        int count = examQuestionDao.findQuestionIdsByExam(examId).size();
        if (count == 0) {
            throw new BusinessException("试卷尚未组卷，无法发布");
        }
        examDao.updateStatus(examId, 1);
        SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        notificationService.pushToStudents("新考试发布：" + exam.getTitle(),
                "《" + exam.getTitle() + "》已发布，考试时间 " + fmt.format(exam.getStartTime()) + " 至 "
                        + fmt.format(exam.getEndTime()) + "，时长 " + exam.getDurationMin() + " 分钟，请合理安排时间参加。",
                "EXAM", "/exam/detail?id=" + examId);
    }

    @Override
    public void finish(Integer examId) {
        Exam exam = examDao.findById(examId);
        if (exam == null) {
            throw new BusinessException("考试不存在");
        }
        if (exam.getStatus() == null || exam.getStatus() != 1) {
            throw new BusinessException("只有已发布的考试可以结束");
        }
        examDao.updateStatus(examId, 2);
        // 结束考试时，仍在作答的答卷由系统统一收卷
        recordService.finishExamRecords(examId);
    }

    @Override
    public void delete(Integer examId) {
        Exam exam = examDao.findById(examId);
        if (exam == null) {
            throw new BusinessException("考试不存在");
        }
        if (exam.getStatus() == null || exam.getStatus() != 0) {
            throw new BusinessException("仅草稿状态的考试可以删除，已发布或已结束的考试需保留成绩记录");
        }
        if (exam.getRecordCount() != null && exam.getRecordCount() > 0) {
            throw new BusinessException("该考试已产生考试记录，无法删除");
        }
        try (SqlSession session = MyBatisUtil.openSession(false)) {
            try {
                session.delete(EQ_NS + ".deleteByExam", examId);
                session.delete(E_NS + ".delete", examId);
                session.commit();
            } catch (RuntimeException e) {
                session.rollback();
                throw e;
            }
        }
    }

    @Override
    public List<Exam> findOngoing(Integer userId, int limit) {
        List<Exam> list = examDao.findOngoing(userId, limit);
        for (Exam e : list) {
            e.setState(stateOf(e));
        }
        return list;
    }

    @Override
    public PageResult<Exam> findHall(String keyword, Integer subjectId, String state, Integer userId, int pageNum, int pageSize) {
        int page = Math.max(pageNum, 1);
        int size = Math.max(pageSize, 1);
        String kw = WebUtil.trim(keyword);
        String st = WebUtil.trim(state);
        if (!"ongoing".equals(st) && !"upcoming".equals(st) && !"ended".equals(st)) {
            st = null;
        }
        int total = examDao.countHall(kw.isEmpty() ? null : kw, subjectId, st, userId);
        List<Exam> list = examDao.findHall(kw.isEmpty() ? null : kw, subjectId, st, userId, (page - 1) * size, size);
        for (Exam e : list) {
            e.setState(stateOf(e));
        }
        return new PageResult<>(list, total, page, size);
    }

    @Override
    public String stateOf(Exam exam) {
        if (exam == null || exam.getStatus() == null) {
            return "draft";
        }
        if (exam.getStatus() == 0) {
            return "draft";
        }
        if (exam.getStatus() == 2) {
            return "ended";
        }
        Date now = new Date();
        if (exam.getStartTime() != null && now.before(exam.getStartTime())) {
            return "upcoming";
        }
        if (exam.getEndTime() != null && now.after(exam.getEndTime())) {
            return "ended";
        }
        return "ongoing";
    }
}
