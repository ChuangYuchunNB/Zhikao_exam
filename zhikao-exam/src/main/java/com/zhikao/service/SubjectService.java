package com.zhikao.service;

import com.zhikao.entity.Subject;

import java.util.List;

/**
 * 考试科目业务接口。
 */
public interface SubjectService {

    List<Subject> listAll();

    List<Subject> listActive();

    Subject getById(Integer id);

    void save(Subject subject);

    void delete(Integer id);

    void toggleStatus(Integer id);
}
