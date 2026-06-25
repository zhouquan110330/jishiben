package com.example.myapplication;

import android.content.ContentValues;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity implements NoteAdapter.OnNoteClickListener {
    private RecyclerView rvNotes;
    private NoteAdapter adapter;
    private List<Note> noteList = new ArrayList<>();
    private DBHelper dbHelper;
    private int currentUserId;
    private String currentUsername;
    private EditText etSearch;
    private Spinner spFilterTag;
    private Spinner spFilterTime;
    private RelativeLayout llRoot;

    private String currentFilterTag = "全部标签";
    private String currentTimeFilter = "全部时间";
    private static final int BG_PICK = 200;
    private static final int REQ_EDIT_NOTE = 100;
    private static final int REQ_PICK_AVATAR = 300;

    @Override
    //如何判断用户是否已登录？未登录如何拦截？
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        try {
            setContentView(R.layout.activity_main);

            llRoot = findViewById(R.id.ll_root);
            rvNotes = findViewById(R.id.rv_notes);
            etSearch = findViewById(R.id.et_search);
            spFilterTag = findViewById(R.id.sp_filter_tag);
            spFilterTime = findViewById(R.id.sp_filter_time);
            Button btnAdd = findViewById(R.id.btn_add);
            ImageView ivAvatar = findViewById(R.id.iv_avatar);
            ImageView ivLogout = findViewById(R.id.iv_logout);
            TextView tvUsername = findViewById(R.id.tv_username);

            dbHelper = new DBHelper(this);

            //读取user_info里login_user_id，默认值 - 1；
            //userId=-1：说明无登录缓存，Intent 跳转登录页并 finish 当前首页；
            //有正常 ID：加载用户信息、笔记列表。
            SharedPreferences sp = getSharedPreferences("user_info", MODE_PRIVATE);
            currentUserId = sp.getInt("login_user_id", -1);
            currentUsername = sp.getString("login_username", "用户");

            if (currentUserId == -1) {
                startActivity(new Intent(this, LoginActivity.class));
                finish();
                return;
            }

            tvUsername.setText(currentUsername);

            //加载用户头像：loadUserAvatar()
            loadUserAvatar();

            ivAvatar.setOnClickListener(v -> showUserProfile());

            ivLogout.setOnClickListener(v -> showLogoutDialog());

            ArrayAdapter<CharSequence> tagAdapter = ArrayAdapter.createFromResource(this,
                    R.array.filter_tag_list, android.R.layout.simple_spinner_item);
            tagAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spFilterTag.setAdapter(tagAdapter);
            spFilterTag.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                    currentFilterTag = parent.getItemAtPosition(position).toString();
                    loadNotes(etSearch.getText().toString().trim());
                }
                @Override
                public void onNothingSelected(AdapterView<?> parent) {}
            });

            ArrayAdapter<CharSequence> timeAdapter = ArrayAdapter.createFromResource(this,
                    R.array.time_filter_list, android.R.layout.simple_spinner_item);
            timeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spFilterTime.setAdapter(timeAdapter);
            spFilterTime.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                    currentTimeFilter = parent.getItemAtPosition(position).toString();
                    loadNotes(etSearch.getText().toString().trim());
                }
                @Override
                public void onNothingSelected(AdapterView<?> parent) {}
            });

            rvNotes.setLayoutManager(new LinearLayoutManager(this));
            adapter = new NoteAdapter(noteList, this);
            rvNotes.setAdapter(adapter);

            loadNotes("");

            btnAdd.setOnClickListener(v -> {
                Intent intent = new Intent(MainActivity.this, NoteEditActivity.class);
                startActivityForResult(intent, REQ_EDIT_NOTE);
            });

            etSearch.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    loadNotes(s.toString().trim());
                }
                @Override
                public void afterTextChanged(Editable s) {}
            });
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "启动失败: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        try {
            loadNotes(etSearch.getText().toString().trim());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadUserAvatar() {
        //加载用户头像：loadUserAvatar()
        try {
            SQLiteDatabase db = dbHelper.getReadableDatabase();
            Cursor cursor = db.query(DBHelper.TABLE_USER,
                    new String[]{DBHelper.COL_AVATAR_PATH},
                    DBHelper.COL_USER_ID + "=?",
                    new String[]{String.valueOf(currentUserId)},
                    null, null, null);

            if (cursor.moveToFirst()) {
                String avatarPath = cursor.getString(0);
                if (!TextUtils.isEmpty(avatarPath)) {
                    ImageView ivAvatar = findViewById(R.id.iv_avatar);
                    ivAvatar.setImageURI(Uri.parse(avatarPath));
                }
            }
            cursor.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void showUserProfile() {
        //弹窗个人信息：showUserProfile()
        try {
            SQLiteDatabase db = dbHelper.getReadableDatabase();
            Cursor cursor = db.query(DBHelper.TABLE_USER,
                    new String[]{DBHelper.COL_USERNAME, DBHelper.COL_REGISTER_TIME},
                    DBHelper.COL_USER_ID + "=?",
                    new String[]{String.valueOf(currentUserId)},
                    null, null, null);

            StringBuilder message = new StringBuilder();
            if (cursor.moveToFirst()) {
                String username = cursor.getString(0);
                String registerTime = cursor.getString(1);

                message.append("用户名：").append(username).append("\n\n");
                message.append("用户ID：").append(currentUserId).append("\n\n");

                if (registerTime != null && !registerTime.isEmpty()) {
                    message.append("注册时间：").append(registerTime);
                } else {
                    String currentTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
                            .format(new Date());
                    message.append("注册时间：").append(currentTime);

                    ContentValues cv = new ContentValues();
                    cv.put(DBHelper.COL_REGISTER_TIME, currentTime);
                    db.update(DBHelper.TABLE_USER, cv,
                            DBHelper.COL_USER_ID + "=?",
                            new String[]{String.valueOf(currentUserId)});
                }
            }
            cursor.close();

            //弹窗：AlertDialog展示个人信息、更换头像按钮
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setTitle("个人信息")
                    .setMessage(message.toString())
                    .setPositiveButton("确定", null)
                    .setNeutralButton("更换头像", (dialog, which) -> pickAvatar())
                    .show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void pickAvatar() {
        //相册：MediaStore.Images.Media、Intent.ACTION_PICK相册跳转
        Intent intent = new Intent(Intent.ACTION_PICK,
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, REQ_PICK_AVATAR);
    }

    private void showLogoutDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("退出登录")
                .setMessage("确定要退出登录吗？")
                .setPositiveButton("确定", (dialog, which) -> logout())
                .setNegativeButton("取消", null)
                .show();
    }

    private void logout() {
        SharedPreferences sp = getSharedPreferences("user_info", MODE_PRIVATE);
        sp.edit().clear().apply();

        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
        Toast.makeText(this, "已退出登录", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onBackPressed() {
        new AlertDialog.Builder(this)
                .setTitle("提示")
                .setMessage("确定要退出应用吗？")
                .setPositiveButton("确定", (dialog, which) -> {
                    Intent intent = new Intent(this, LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton("取消", null)
                .show();
    }

    //登录用户 ID（必选）、标签分类、时间范围（今日 / 近 7 天）、标题 / 内容关键词模糊搜索
    //用到组件：Spinner下拉筛选器、EditText搜索框、TextWatcher实时监听输入、SQLite 动态条件拼接、StringBuilder、List<String>参数集合

    private void loadNotes(String keyword) {
        try {
            noteList.clear();
            SQLiteDatabase db = dbHelper.getReadableDatabase();
            StringBuilder selection = new StringBuilder();
            List<String> argsList = new ArrayList<>();

            selection.append(DBHelper.COL_NOTE_USER_ID).append(" = ?");
            argsList.add(String.valueOf(currentUserId));

            if (!"全部标签".equals(currentFilterTag)) {
                selection.append(" AND ").append(DBHelper.COL_TAG).append(" = ?");
                argsList.add(currentFilterTag);
            }

            SimpleDateFormat sdfDay = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            String today = sdfDay.format(new Date());
            Calendar calendar = Calendar.getInstance();
            calendar.add(Calendar.DAY_OF_MONTH, -7);
            String sevenDaysAgo = sdfDay.format(calendar.getTime());

            if ("今日笔记".equals(currentTimeFilter)) {
                selection.append(" AND ").append(DBHelper.COL_CREATE_TIME).append(" LIKE ?");
                argsList.add(today + "%");
            } else if ("近7天笔记".equals(currentTimeFilter)) {
                selection.append(" AND ").append(DBHelper.COL_CREATE_TIME).append(" >= ?");
                argsList.add(sevenDaysAgo);
            }

            if (!TextUtils.isEmpty(keyword)) {
                selection.append(" AND (")
                        .append(DBHelper.COL_TITLE).append(" LIKE ? OR ")
                        .append(DBHelper.COL_CONTENT).append(" LIKE ?)");
                argsList.add("%" + keyword + "%");
                argsList.add("%" + keyword + "%");
            }

            Cursor cursor = db.query(
                    DBHelper.TABLE_NOTE,
                    null,
                    selection.toString(),
                    argsList.toArray(new String[0]),
                    null,
                    null,
                    DBHelper.COL_CREATE_TIME + " DESC"
            );

            while (cursor.moveToNext()) {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(DBHelper.COL_NOTE_ID));
                String title = cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COL_TITLE));
                String content = cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COL_CONTENT));
                String createTime = cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COL_CREATE_TIME));
                String updateTime = cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COL_UPDATE_TIME));
                String tag = cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COL_TAG));
                String imgPath = cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COL_IMAGE_PATH));
                String remind = cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COL_REMIND_TIME));
                int textSize = cursor.getInt(cursor.getColumnIndexOrThrow(DBHelper.COL_TEXT_SIZE));
                int textColor = cursor.getInt(cursor.getColumnIndexOrThrow(DBHelper.COL_TEXT_COLOR));
                int uid = cursor.getInt(cursor.getColumnIndexOrThrow(DBHelper.COL_NOTE_USER_ID));

                noteList.add(new Note(id, title, content, createTime, updateTime, tag, imgPath, remind, textSize, textColor, uid));
            }
            cursor.close();
            adapter.notifyDataSetChanged();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onEdit(int position) {
        Note note = noteList.get(position);
        Intent intent = new Intent(this, NoteEditActivity.class);
        intent.putExtra("note_id", note.getId());
        startActivityForResult(intent, REQ_EDIT_NOTE);
    }

    @Override
    //1）条目删除按钮绑定点击事件，传递条目下标给首页；
    //2）首页拿到下标获取对应Note实体，拿到笔记 id；
    //3）获取可写数据库getWritableDatabase()，执行db.delete()根据 note_id 删除对应记录；
    //4）重新调用loadNotes()重载笔记数据，适配器刷新列表，弹出删除成功提示。
    public void onDelete(int position) {
        Note note = noteList.get(position);
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.delete(DBHelper.TABLE_NOTE, DBHelper.COL_NOTE_ID + "=?", new String[]{String.valueOf(note.getId())});
        loadNotes(etSearch.getText().toString().trim());
        Toast.makeText(this, "删除成功", Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQ_PICK_AVATAR && resultCode == RESULT_OK && data != null) {
            Uri uri = data.getData();
            String path = getRealPathFromURI(uri);

            if (path != null) {
                ImageView ivAvatar = findViewById(R.id.iv_avatar);
                ivAvatar.setImageURI(uri);

                try {
                    SQLiteDatabase db = dbHelper.getWritableDatabase();
                    ContentValues cv = new ContentValues();
                    cv.put(DBHelper.COL_AVATAR_PATH, path);
                    db.update(DBHelper.TABLE_USER, cv,
                            DBHelper.COL_USER_ID + "=?",
                            new String[]{String.valueOf(currentUserId)});
                    Toast.makeText(this, "头像更换成功", Toast.LENGTH_SHORT).show();
                } catch (Exception e) {
                    e.printStackTrace();
                    Toast.makeText(this, "头像保存失败", Toast.LENGTH_SHORT).show();
                }
            }
        }

        if (requestCode == REQ_EDIT_NOTE) {
            loadNotes(etSearch.getText().toString().trim());
        }
    }

    private String getRealPathFromURI(Uri contentUri) {
        try {
            String[] proj = {MediaStore.Images.Media.DATA};
            Cursor cursor = getContentResolver().query(contentUri, proj, null, null, null);
            if (cursor == null) return null;
            int idx = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATA);
            cursor.moveToFirst();
            String path = cursor.getString(idx);
            cursor.close();
            return path;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
