package com.zhikao.service.impl;

import com.zhikao.common.BusinessException;
import com.zhikao.common.PageResult;
import com.zhikao.dao.ExamQuestionDao;
import com.zhikao.dao.QuestionDao;
import com.zhikao.dao.SubjectDao;
import com.zhikao.dao.impl.ExamQuestionDaoImpl;
import com.zhikao.dao.impl.QuestionDaoImpl;
import com.zhikao.dao.impl.SubjectDaoImpl;
import com.zhikao.entity.Question;
import com.zhikao.service.QuestionService;
import com.zhikao.util.JsonUtil;
import com.zhikao.util.WebUtil;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;

/**
 * 题库业务实现：按题型校验选项与答案格式，被试卷引用的题目禁止删除。
 */
public class QuestionServiceImpl implements QuestionService {

    private final QuestionDao questionDao = new QuestionDaoImpl();
    private final SubjectDao subjectDao = new SubjectDaoImpl();
    private final ExamQuestionDao examQuestionDao = new ExamQuestionDaoImpl();

    @Override
    public PageResult<Question> findPage(Integer subjectId, Integer type, Integer difficulty, String keyword, int pageNum, int pageSize) {
        int page = Math.max(pageNum, 1);
        int size = Math.max(pageSize, 1);
        String kw = WebUtil.trim(keyword);
        int total = questionDao.count(subjectId, type, difficulty, kw.isEmpty() ? null : kw);
        List<Question> list = questionDao.findPage(subjectId, type, difficulty, kw.isEmpty() ? null : kw, (page - 1) * size, size);
        return new PageResult<>(list, total, page, size);
    }

    @Override
    public Question getById(Integer id) {
        return questionDao.findById(id);
    }

    @Override
    public void save(Question q) {
        if (q == null) {
            throw new BusinessException("题目信息不能为空");
        }
        if (q.getSubjectId() == null || subjectDao.findById(q.getSubjectId()) == null) {
            throw new BusinessException("请选择所属科目");
        }
        if (q.getType() == null || q.getType() < 1 || q.getType() > 5) {
            throw new BusinessException("题型不正确");
        }
        if (q.getDifficulty() == null || q.getDifficulty() < 1 || q.getDifficulty() > 3) {
            throw new BusinessException("难度不正确");
        }
        String content = WebUtil.trim(q.getContent());
        if (content.length() < 2 || content.length() > 1000) {
            throw new BusinessException("题干长度需在 2~1000 个字符之间");
        }
        if (q.getScore() == null || q.getScore().compareTo(BigDecimal.ZERO) <= 0
                || q.getScore().compareTo(new BigDecimal("100")) > 0) {
            throw new BusinessException("建议分值需在 0~100 之间");
        }
        String analysis = q.getAnalysis() == null ? "" : q.getAnalysis().trim();
        if (analysis.length() > 1000) {
            throw new BusinessException("答案解析不能超过 1000 个字符");
        }
        q.setContent(content);
        q.setAnalysis(analysis.isEmpty() ? null : analysis);
        if (q.getStatus() == null) {
            q.setStatus(1);
        }

        int type = q.getType();
        if (type == 1 || type == 2) {
            List<String> opts = new ArrayList<>();
            for (String o : q.getOptionList()) {
                if (!WebUtil.isBlank(o)) {
                    opts.add(o.trim());
                }
            }
            if (opts.size() < 2 || opts.size() > 8) {
                throw new BusinessException("选择题需要 2~8 个非空选项");
            }
            for (String o : opts) {
                if (o.length() > 200) {
                    throw new BusinessException("单个选项不能超过 200 个字符");
                }
            }
            try {
                q.setOptions(JsonUtil.mapper().writeValueAsString(opts));
            } catch (Exception e) {
                throw new BusinessException("选项格式不正确");
            }
            String ans = WebUtil.trim(q.getAnswer()).toUpperCase();
            if (ans.isEmpty()) {
                throw new BusinessException("请设置正确答案");
            }
            char maxChar = (char) ('A' + opts.size() - 1);
            TreeSet<Character> letters = new TreeSet<>();
            for (int i = 0; i < ans.length(); i++) {
                char c = ans.charAt(i);
                if (c < 'A' || c > maxChar) {
                    throw new BusinessException("正确答案超出了选项范围");
                }
                if (!letters.add(c)) {
                    throw new BusinessException("正确答案中存在重复选项");
                }
            }
            if (type == 1 && letters.size() != 1) {
                throw new BusinessException("单选题答案只能设置一个选项");
            }
            if (type == 2 && letters.size() < 2) {
                throw new BusinessException("多选题答案至少需要两个选项");
            }
            StringBuilder normalized = new StringBuilder();
            for (Character c : letters) {
                normalized.append(c);
            }
            q.setAnswer(normalized.toString());
        } else if (type == 3) {
            String ans = WebUtil.trim(q.getAnswer());
            if (!"对".equals(ans) && !"错".equals(ans)) {
                throw new BusinessException("判断题答案只能为“对”或“错”");
            }
            q.setOptions(null);
            q.setAnswer(ans);
        } else {
            String ans = WebUtil.trim(q.getAnswer());
            if (ans.isEmpty() || ans.length() > 500) {
                throw new BusinessException("请填写参考答案（1~500 个字符）");
            }
            q.setOptions(null);
            q.setAnswer(ans);
        }

        if (q.getId() == null) {
            questionDao.insert(q);
        } else {
            if (questionDao.findById(q.getId()) == null) {
                throw new BusinessException("题目不存在或已被删除");
            }
            questionDao.update(q);
        }
    }

    @Override
    public void delete(Integer id) {
        if (id == null || questionDao.findById(id) == null) {
            throw new BusinessException("题目不存在");
        }
        int refCount = examQuestionDao.countByQuestion(id);
        if (refCount > 0) {
            throw new BusinessException("该题目已被 " + refCount + " 场考试引用，无法删除");
        }
        questionDao.delete(id);
    }

    @Override
    public List<Question> findForPaper(Integer subjectId, Integer type, Integer difficulty, String keyword) {
        String kw = WebUtil.trim(keyword);
        return questionDao.findForPaper(subjectId, type, difficulty, kw.isEmpty() ? null : kw);
    }

    @Override
    public int countAll() {
        return questionDao.countAll();
    }
}
