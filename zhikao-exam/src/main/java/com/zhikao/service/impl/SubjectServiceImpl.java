package com.zhikao.service.impl;

import com.zhikao.common.BusinessException;
import com.zhikao.dao.ExamDao;
import com.zhikao.dao.QuestionDao;
import com.zhikao.dao.SubjectDao;
import com.zhikao.dao.impl.ExamDaoImpl;
import com.zhikao.dao.impl.QuestionDaoImpl;
import com.zhikao.dao.impl.SubjectDaoImpl;
import com.zhikao.entity.Subject;
import com.zhikao.service.SubjectService;
import com.zhikao.util.WebUtil;

import java.util.List;

/**
 * 考试科目业务实现：删除前校验科目下是否存在题目或考试，保证引用完整性。
 */
public class SubjectServiceImpl implements SubjectService {

    private final SubjectDao subjectDao = new SubjectDaoImpl();
    private final QuestionDao questionDao = new QuestionDaoImpl();
    private final ExamDao examDao = new ExamDaoImpl();

    @Override
    public List<Subject> listAll() {
        return subjectDao.findAll();
    }

    @Override
    public List<Subject> listActive() {
        return subjectDao.findActive();
    }

    @Override
    public Subject getById(Integer id) {
        return subjectDao.findById(id);
    }

    @Override
    public void save(Subject subject) {
        if (subject == null) {
            throw new BusinessException("科目信息不能为空");
        }
        String name = WebUtil.trim(subject.getName());
        if (name.length() < 2 || name.length() > 40) {
            throw new BusinessException("科目名称需为 2~40 个字符");
        }
        for (Subject exist : subjectDao.findAll()) {
            if (exist.getName().equals(name) && !exist.getId().equals(subject.getId())) {
                throw new BusinessException("已存在同名科目");
            }
        }
        String icon = WebUtil.trim(subject.getIcon());
        subject.setName(name);
        subject.setIcon(icon.isEmpty() ? "📘" : icon);
        subject.setDescription(WebUtil.trim(subject.getDescription()).isEmpty() ? null : WebUtil.trim(subject.getDescription()));
        if (subject.getSortOrder() == null) {
            subject.setSortOrder(0);
        }
        if (subject.getStatus() == null) {
            subject.setStatus(1);
        }
        if (subject.getId() == null) {
            subjectDao.insert(subject);
        } else {
            if (subjectDao.findById(subject.getId()) == null) {
                throw new BusinessException("科目不存在");
            }
            subjectDao.update(subject);
        }
    }

    @Override
    public void delete(Integer id) {
        Subject db = subjectDao.findById(id);
        if (db == null) {
            throw new BusinessException("科目不存在");
        }
        int questionCount = questionDao.countBySubject(id);
        if (questionCount > 0) {
            throw new BusinessException("该科目下还有 " + questionCount + " 道题目，请先清理题库后再删除");
        }
        int examCount = examDao.countBySubject(id);
        if (examCount > 0) {
            throw new BusinessException("该科目下还有 " + examCount + " 场考试，无法删除");
        }
        subjectDao.delete(id);
    }

    @Override
    public void toggleStatus(Integer id) {
        Subject db = subjectDao.findById(id);
        if (db == null) {
            throw new BusinessException("科目不存在");
        }
        subjectDao.updateStatus(id, db.getStatus() != null && db.getStatus() == 1 ? 0 : 1);
    }
}
