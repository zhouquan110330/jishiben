package com.example.myapplication;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
/**
 * 登录页面Activity
 * 功能：记住密码缓存、账号数据库校验、跳转注册/首页、双击返回退出
 * 布局文件：activity_login.xml
 * 依赖：DBHelper操作user表，SharedPreferences存储账号缓存
 */
public class LoginActivity extends AppCompatActivity {
    private EditText etUsername, etPassword;
    private CheckBox cbRemember;
    private DBHelper dbHelper;
    //轻量存储，保存记住密码信息
    private SharedPreferences sp;
    //记录返回按键时间，实现双击退出
    private long exitTime;

    @Override
    public void onBackPressed() {
        //两次点击间隔大于2秒提示，小于则关闭页面
        if ((System.currentTimeMillis() - exitTime) > 2000) {
            Toast.makeText(this, "再按一次退出应用", Toast.LENGTH_SHORT).show();
            exitTime = System.currentTimeMillis();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    //页面初始化onCreate：绑定控件、初始化DBHelper和SharedPreferences；读取缓存，勾选记住密码则自动回填账号密码；
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        //加载登录布局
        setContentView(R.layout.activity_login);
        //绑定页面控件
        etUsername = findViewById(R.id.et_username);
        etPassword = findViewById(R.id.et_password);
        cbRemember = findViewById(R.id.cb_remember);
        Button btnLogin = findViewById(R.id.btn_login);
        Button btnRegister = findViewById(R.id.btn_register);
        //初始化数据库工具
        dbHelper = new DBHelper(this);
        //初始化登录缓存文件
        sp = getSharedPreferences("login_info", MODE_PRIVATE);
        //读取记住密码，自动回填输入框
        if (sp.getBoolean("remember", false)) {
            etUsername.setText(sp.getString("username", ""));
            etPassword.setText(sp.getString("password", ""));
            cbRemember.setChecked(true);
        }
        //登录按钮点击事件
        btnLogin.setOnClickListener(v -> login());
        //跳转注册页面
        btnRegister.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
        });
    }

    /**
     * 登录核心逻辑：账号校验+缓存登录用户
     */
    //登录按钮点击触发login()方法：
    private void login() {
        //获取输入框文本并去除空格
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        //判空提示
        if (TextUtils.isEmpty(username) || TextUtils.isEmpty(password)) {
            Toast.makeText(this, "用户名或密码不能为空", Toast.LENGTH_SHORT).show();
            return;
        }
        //获取只读数据库对象查询用户表
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        //条件：用户名+密码完全匹配
        Cursor cursor = db.query(DBHelper.TABLE_USER,
                //db.query()根据用户名 + 密码双条件查询 user 表；
                new String[]{DBHelper.COL_USER_ID},
                DBHelper.COL_USERNAME + "=? AND " + DBHelper.COL_PASSWORD + "=?",
                new String[]{username, password}, null, null, null);
        //游标存在数据=账号正确
        if (cursor.moveToFirst()) {
            //cursor.moveToFirst()判断是否查到用户：
            int userId = cursor.getInt(0);
            //保存当前登录用户ID到user_info缓存
            SharedPreferences userSp = getSharedPreferences("user_info", MODE_PRIVATE);
            userSp.edit().putInt("login_user_id", userId)
                    .putString("login_username", username).apply();
            //判断是否记住密码，更新缓存
            if (cbRemember.isChecked()) {
                sp.edit().putBoolean("remember", true)
                        .putString("username", username)
                        .putString("password", password).apply();
            } else {
                sp.edit().remove("remember").remove("username").remove("password").apply();
            }
            Toast.makeText(this, "登录成功", Toast.LENGTH_SHORT).show();
            //跳转首页，关闭登录页
            startActivity(new Intent(this, MainActivity.class));
            finish();
        } else {
            Toast.makeText(this, "用户名或密码错误", Toast.LENGTH_SHORT).show();
        }
        //游标必须关闭，防止内存泄漏
        cursor.close();
    }
}