package com.zhikao.service.impl;

import com.zhikao.common.BusinessException;
import com.zhikao.common.PageResult;
import com.zhikao.dao.UserDao;
import com.zhikao.dao.impl.UserDaoImpl;
import com.zhikao.entity.User;
import com.zhikao.service.UserService;
import com.zhikao.util.MD5Util;
import com.zhikao.util.WebUtil;

import java.util.List;

/**
 * 用户业务实现：MD5 加盐校验密码，注册与后台新增用户时自动生成随机盐值。
 */
public class UserServiceImpl implements UserService {

    private final UserDao userDao = new UserDaoImpl();

    @Override
    public User login(String username, String password) {
        String name = WebUtil.trim(username);
        if (name.isEmpty() || WebUtil.isBlank(password)) {
            throw new BusinessException("请输入账号和密码");
        }
        User user = userDao.findByUsername(name);
        if (user == null) {
            throw new BusinessException("账号或密码错误");
        }
        if (user.getStatus() == null || user.getStatus() != 1) {
            throw new BusinessException("账号已被禁用，请联系教务处管理员");
        }
        String encrypted = MD5Util.encrypt(password, user.getSalt());
        if (!encrypted.equals(user.getPassword())) {
            throw new BusinessException("账号或密码错误");
        }
        userDao.updateLoginTime(user.getId());
        // 不把密码与盐值带入 Session
        user.setPassword(null);
        user.setSalt(null);
        return user;
    }

    @Override
    public void register(User user) {
        String username = WebUtil.trim(user.getUsername());
        if (!username.matches("^[a-zA-Z0-9_]{4,20}$")) {
            throw new BusinessException("账号需为 4~20 位字母、数字或下划线");
        }
        String password = user.getPassword() == null ? "" : user.getPassword();
        if (password.length() < 6 || password.length() > 20) {
            throw new BusinessException("密码长度需为 6~20 位");
        }
        String realName = WebUtil.trim(user.getRealName());
        if (realName.length() < 2 || realName.length() > 20) {
            throw new BusinessException("请填写 2~20 个字符的真实姓名");
        }
        String studentNo = WebUtil.trim(user.getStudentNo());
        if (!studentNo.matches("^\\d{8,20}$")) {
            throw new BusinessException("学号需为 8~20 位数字");
        }
        checkContact(WebUtil.trim(user.getPhone()), WebUtil.trim(user.getEmail()));
        if (userDao.findByUsername(username) != null) {
            throw new BusinessException("该账号已被注册，请更换账号");
        }
        String salt = MD5Util.generateSalt();
        user.setUsername(username);
        user.setSalt(salt);
        user.setPassword(MD5Util.encrypt(password, salt));
        user.setRealName(realName);
        user.setStudentNo(studentNo);
        user.setCollege(limit(WebUtil.trim(user.getCollege()), 50, "学院名称不能超过 50 个字符"));
        user.setMajor(limit(WebUtil.trim(user.getMajor()), 50, "专业名称不能超过 50 个字符"));
        user.setRole("STUDENT");
        user.setStatus(1);
        userDao.insert(user);
    }

    @Override
    public User getById(Integer id) {
        return userDao.findById(id);
    }

    @Override
    public void updateProfile(Integer userId, String realName, String college, String major, String phone, String email) {
        User db = userDao.findById(userId);
        if (db == null) {
            throw new BusinessException("用户不存在");
        }
        String name = WebUtil.trim(realName);
        if (name.length() < 2 || name.length() > 20) {
            throw new BusinessException("请填写 2~20 个字符的真实姓名");
        }
        String ph = WebUtil.trim(phone);
        String em = WebUtil.trim(email);
        checkContact(ph, em);
        db.setRealName(name);
        db.setCollege(limit(WebUtil.trim(college), 50, "学院名称不能超过 50 个字符"));
        db.setMajor(limit(WebUtil.trim(major), 50, "专业名称不能超过 50 个字符"));
        db.setPhone(ph.isEmpty() ? null : ph);
        db.setEmail(em.isEmpty() ? null : em);
        userDao.updateProfile(db);
    }

    @Override
    public void changePassword(Integer userId, String oldPassword, String newPassword, String confirmPassword) {
        User db = userDao.findById(userId);
        if (db == null) {
            throw new BusinessException("用户不存在");
        }
        if (WebUtil.isBlank(oldPassword)) {
            throw new BusinessException("请输入原密码");
        }
        if (!MD5Util.encrypt(oldPassword, db.getSalt()).equals(db.getPassword())) {
            throw new BusinessException("原密码不正确");
        }
        if (newPassword == null || newPassword.length() < 6 || newPassword.length() > 20) {
            throw new BusinessException("新密码长度需为 6~20 位");
        }
        if (!newPassword.equals(confirmPassword)) {
            throw new BusinessException("两次输入的新密码不一致");
        }
        if (newPassword.equals(oldPassword)) {
            throw new BusinessException("新密码不能与原密码相同");
        }
        String salt = MD5Util.generateSalt();
        userDao.updatePassword(userId, MD5Util.encrypt(newPassword, salt), salt);
    }

    @Override
    public PageResult<User> findPage(String keyword, String role, Integer status, int pageNum, int pageSize) {
        int page = Math.max(pageNum, 1);
        int size = Math.max(pageSize, 1);
        String kw = WebUtil.trim(keyword);
        String r = WebUtil.trim(role);
        int total = userDao.count(kw.isEmpty() ? null : kw, r.isEmpty() ? null : r, status);
        List<User> list = userDao.findPage(kw.isEmpty() ? null : kw, r.isEmpty() ? null : r, status, (page - 1) * size, size);
        return new PageResult<>(list, total, page, size);
    }

    @Override
    public void addByAdmin(User user, String rawPassword) {
        String username = WebUtil.trim(user.getUsername());
        if (!username.matches("^[a-zA-Z0-9_]{4,20}$")) {
            throw new BusinessException("账号需为 4~20 位字母、数字或下划线");
        }
        if (userDao.findByUsername(username) != null) {
            throw new BusinessException("该账号已存在");
        }
        String realName = WebUtil.trim(user.getRealName());
        if (realName.length() < 2 || realName.length() > 20) {
            throw new BusinessException("请输入 2~20 个字符的真实姓名");
        }
        String pwd = WebUtil.isBlank(rawPassword) ? "123456" : rawPassword;
        if (pwd.length() < 6 || pwd.length() > 20) {
            throw new BusinessException("初始密码长度需为 6~20 位");
        }
        String role = "ADMIN".equals(user.getRole()) ? "ADMIN" : "STUDENT";
        String salt = MD5Util.generateSalt();
        user.setUsername(username);
        user.setRealName(realName);
        user.setRole(role);
        if ("ADMIN".equals(role)) {
            user.setStudentNo(null);
        } else {
            String no = WebUtil.trim(user.getStudentNo());
            if (!no.isEmpty() && !no.matches("^\\d{6,20}$")) {
                throw new BusinessException("学号需为 6~20 位数字");
            }
            user.setStudentNo(no.isEmpty() ? null : no);
        }
        user.setSalt(salt);
        user.setPassword(MD5Util.encrypt(pwd, salt));
        user.setPhone(WebUtil.trim(user.getPhone()).isEmpty() ? null : WebUtil.trim(user.getPhone()));
        user.setEmail(WebUtil.trim(user.getEmail()).isEmpty() ? null : WebUtil.trim(user.getEmail()));
        user.setCollege(WebUtil.trim(user.getCollege()).isEmpty() ? null : WebUtil.trim(user.getCollege()));
        user.setMajor(WebUtil.trim(user.getMajor()).isEmpty() ? null : WebUtil.trim(user.getMajor()));
        userDao.insert(user);
    }

    @Override
    public void updateByAdmin(User user) {
        User db = userDao.findById(user.getId());
        if (db == null) {
            throw new BusinessException("用户不存在");
        }
        String realName = WebUtil.trim(user.getRealName());
        if (realName.length() < 2 || realName.length() > 20) {
            throw new BusinessException("请输入 2~20 个字符的真实姓名");
        }
        String role = "ADMIN".equals(user.getRole()) ? "ADMIN" : "STUDENT";
        // 内置超级管理员（id=1）角色不可被修改
        if (db.getId() == 1) {
            role = "ADMIN";
        }
        db.setRealName(realName);
        db.setRole(role);
        db.setStudentNo(role.equals("ADMIN") ? null : (WebUtil.trim(user.getStudentNo()).isEmpty() ? null : WebUtil.trim(user.getStudentNo())));
        db.setCollege(WebUtil.trim(user.getCollege()).isEmpty() ? null : WebUtil.trim(user.getCollege()));
        db.setMajor(WebUtil.trim(user.getMajor()).isEmpty() ? null : WebUtil.trim(user.getMajor()));
        db.setPhone(WebUtil.trim(user.getPhone()).isEmpty() ? null : WebUtil.trim(user.getPhone()));
        db.setEmail(WebUtil.trim(user.getEmail()).isEmpty() ? null : WebUtil.trim(user.getEmail()));
        userDao.updateByAdmin(db);
    }

    @Override
    public void toggleStatus(Integer id) {
        User db = userDao.findById(id);
        if (db == null) {
            throw new BusinessException("用户不存在");
        }
        if ("ADMIN".equals(db.getRole())) {
            throw new BusinessException("管理员账号不允许禁用或启用");
        }
        userDao.updateStatus(id, db.getStatus() != null && db.getStatus() == 1 ? 0 : 1);
    }

    @Override
    public void resetPassword(Integer id) {
        User db = userDao.findById(id);
        if (db == null) {
            throw new BusinessException("用户不存在");
        }
        String salt = MD5Util.generateSalt();
        userDao.updatePassword(id, MD5Util.encrypt("123456", salt), salt);
    }

    private void checkContact(String phone, String email) {
        if (!phone.isEmpty() && !phone.matches("^[0-9\\-]{6,20}$")) {
            throw new BusinessException("手机号格式不正确");
        }
        if (!email.isEmpty() && !email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw new BusinessException("邮箱格式不正确");
        }
    }

    private String limit(String value, int max, String message) {
        if (value.length() > max) {
            throw new BusinessException(message);
        }
        return value;
    }
}
