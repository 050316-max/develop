package com.campus.lab.service;

import com.campus.lab.common.BizException;
import com.campus.lab.common.Hash;
import com.campus.lab.common.Row;
import com.campus.lab.common.Str;
import com.campus.lab.dao.UserDao;

import java.util.regex.Pattern;

/** 认证与账号。 */
public final class AuthService {

    private static final Pattern USERNAME = Pattern.compile("^[a-zA-Z0-9_]{3,20}$");

    private AuthService() {
    }

    public static Row login(String username, String password) {
        if (Str.blank(username) || Str.blank(password)) {
            throw new BizException("请输入用户名和密码");
        }
        Row u = UserDao.findByUsername(username.trim());
        if (u == null || !Hash.verify(password, u.str("password"))) {
            throw new BizException("用户名或密码错误");
        }
        if (u.num("status") != 1) {
            throw new BizException("账号已被停用，请联系管理员");
        }
        u.remove("password");
        return u;
    }

    /** 注册只允许学生角色，教师/管理员由管理员后台开通。 */
    public static Row register(String username, String rawPassword, String confirm,
                               String realName, String studentNo, String phone, String email) {
        if (!USERNAME.matcher(Str.trim(username)).matches()) {
            throw new BizException("用户名需为 3~20 位字母、数字或下划线");
        }
        if (rawPassword == null || rawPassword.length() < 6) {
            throw new BizException("密码至少 6 位");
        }
        if (!rawPassword.equals(confirm)) {
            throw new BizException("两次输入的密码不一致");
        }
        if (Str.blank(realName)) {
            throw new BizException("请填写真实姓名");
        }
        if (UserDao.findByUsername(username.trim()) != null) {
            throw new BizException("用户名已存在，请换一个");
        }
        long id = UserDao.insert(username.trim(), Hash.hash(rawPassword), realName.trim(),
                Str.trim(studentNo), Str.trim(phone), Str.trim(email), "STUDENT");
        Row u = UserDao.findById(id);
        if (u != null) {
            u.remove("password");
        }
        return u;
    }

    public static void changePassword(long userId, String oldPassword, String newPassword, String confirm) {
        Row u = UserDao.findById(userId);
        if (u == null) {
            throw new BizException("用户不存在");
        }
        if (!Hash.verify(oldPassword, u.str("password"))) {
            throw new BizException("原密码不正确");
        }
        if (newPassword == null || newPassword.length() < 6) {
            throw new BizException("新密码至少 6 位");
        }
        if (!newPassword.equals(confirm)) {
            throw new BizException("两次输入的新密码不一致");
        }
        UserDao.updatePassword(userId, Hash.hash(newPassword));
    }

    public static String resetPassword(long userId, String newPassword) {
        if (newPassword == null || newPassword.length() < 6) {
            throw new BizException("密码至少 6 位");
        }
        UserDao.updatePassword(userId, Hash.hash(newPassword));
        return "已重置为：" + newPassword;
    }
}
