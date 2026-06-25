package com.example.myapplication;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
/**
 * 用户注册页面
 * 布局activity_register.xml
 * 功能：判断用户名是否重复，插入新用户到user表，返回登录页
 */
public class RegisterActivity extends AppCompatActivity {
    private EditText etUsername, etPassword;
    private DBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
        etUsername = findViewById(R.id.et_username);
        etPassword = findViewById(R.id.et_password);
        Button btnRegister = findViewById(R.id.btn_register);
        dbHelper = new DBHelper(this);
        //绑定注册点击事件
        btnRegister.setOnClickListener(v -> register());
    }

    /**
     * 注册核心逻辑
     */
    private void register() {
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        //非空校验
        if (TextUtils.isEmpty(username) || TextUtils.isEmpty(password)) {
            Toast.makeText(this, "用户名或密码不能为空", Toast.LENGTH_SHORT).show();
            return;
        }
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        //查询同名用户
        Cursor cursor = db.query(DBHelper.TABLE_USER, null,
                DBHelper.COL_USERNAME + "=?",
                new String[]{username}, null, null, null);
        //游标数量>0代表用户名已存在
        if (cursor.getCount() > 0) {
            Toast.makeText(this, "用户名已存在", Toast.LENGTH_SHORT).show();
            cursor.close();
            return;
        }
        cursor.close();
        //获取当前系统注册时间
        //SimpleDateFormat生成注册时间
        String registerTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());
        //ContentValues封装插入数据
        ContentValues values = new ContentValues();
        values.put(DBHelper.COL_USERNAME, username);
        values.put(DBHelper.COL_PASSWORD, password);
        values.put(DBHelper.COL_REGISTER_TIME, registerTime);
        //插入用户表
        long result = db.insert(DBHelper.TABLE_USER, null, values);
        if (result != -1) {
            Toast.makeText(this, "注册成功，请登录", Toast.LENGTH_SHORT);
            finish(); //关闭注册页回到登录
        } else {
            Toast.makeText(this, "注册失败", Toast.LENGTH_SHORT).show();
        }
    }
}