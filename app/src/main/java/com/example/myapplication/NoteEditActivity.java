package com.example.myapplication;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.ContentValues;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class NoteEditActivity extends AppCompatActivity {
    private static final String TAG = "NoteEditActivity";

    private EditText etTitle, etContent;
    private Spinner spTag;
    private String selectedTag = "未分类";
    private String remindTime = "";
    private int textSize = 16;

    private DBHelper dbHelper;
    private int userId;
    private int noteId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_note_edit);

        etTitle = findViewById(R.id.et_title);
        etContent = findViewById(R.id.et_content);
        spTag = findViewById(R.id.sp_tag);
        Button btnSetRemind = findViewById(R.id.btn_set_remind);
        RadioGroup rgTextSize = findViewById(R.id.rg_text_size);

        Button btnSave = findViewById(R.id.btn_save);

        dbHelper = new DBHelper(this);
        userId = getSharedPreferences("user_info", MODE_PRIVATE).getInt("login_user_id", -1);

        Log.d(TAG, "Current userId: " + userId);

        if (userId == -1) {
            Toast.makeText(this, "用户未登录，请重新登录", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        ArrayAdapter<CharSequence> tagAdapter = ArrayAdapter.createFromResource(
                this, R.array.tag_list, android.R.layout.simple_spinner_dropdown_item);
        spTag.setAdapter(tagAdapter);
        spTag.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedTag = parent.getItemAtPosition(position).toString();
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        btnSetRemind.setOnClickListener(v -> showTimeDialog());

        //组件：RadioGroup+3 个RadioButton（小 / 中 / 大）、EditText etContent、note 表text_size整型字段
        //逻辑
        //1）RadioGroup 设置选中监听，选中不同单选框赋值全局变量textSize（14/16/20）；
        //2）实时调用etContent.setTextSize(textSize)即时改变编辑框文字大小；
        //3）保存笔记时将textSize存入数据库；
        //4）编辑旧笔记时，读取库中 textSize，自动选中对应 RadioButton 并同步修改输入框字号。
        rgTextSize.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rb_small) textSize = 14;
            else if (checkedId == R.id.rb_mid) textSize = 16;
            else if (checkedId == R.id.rb_big) textSize = 20;
            etContent.setTextSize(textSize);
        });

        //区分新增 / 编辑逻辑
        //首页跳转时通过 Intent 携带note_id：
        //无传值（note_id=-1）：新建笔记，保存执行db.insert；
        //携带有效 note_id：编辑旧笔记，页面loadNoteData()查询数据库回填所有内容，保存执行db.update；
        noteId = getIntent().getIntExtra("note_id", -1);
        Log.d(TAG, "Is edit mode: " + (noteId != -1));

        if (noteId != -1) {
            loadNoteData();
            btnSave.setText("更新笔记");
        }

        btnSave.setOnClickListener(v -> saveNoteData());
    }

    private void loadNoteData() {
        try {
            SQLiteDatabase db = dbHelper.getReadableDatabase();
            Cursor cursor = db.query(DBHelper.TABLE_NOTE,
                    null,
                    DBHelper.COL_NOTE_ID + "=?",
                    new String[]{String.valueOf(noteId)},
                    null, null, null);

            if (cursor.moveToFirst()) {
                String title = cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COL_TITLE));
                String content = cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COL_CONTENT));
                String tag = cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COL_TAG));
                String remind = cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COL_REMIND_TIME));
                int size = cursor.getInt(cursor.getColumnIndexOrThrow(DBHelper.COL_TEXT_SIZE));

                etTitle.setText(title);
                etContent.setText(content);

                int tagPosition = ((ArrayAdapter<String>) spTag.getAdapter()).getPosition(tag);
                if (tagPosition >= 0) {
                    spTag.setSelection(tagPosition);
                }

                remindTime = remind != null ? remind : "";
                textSize = size;

                if (textSize == 14) {
                    ((RadioGroup) findViewById(R.id.rg_text_size)).check(R.id.rb_small);
                } else if (textSize == 20) {
                    ((RadioGroup) findViewById(R.id.rg_text_size)).check(R.id.rb_big);
                } else {
                    ((RadioGroup) findViewById(R.id.rg_text_size)).check(R.id.rb_mid);
                }
                etContent.setTextSize(textSize);
            }
            cursor.close();
        } catch (Exception e) {
            Log.e(TAG, "loadNoteData error: ", e);
            e.printStackTrace();
        }
    }

    private void showTimeDialog() {
        Calendar cal = Calendar.getInstance();
        new DatePickerDialog(this, (view, y, m, d) -> {
            new TimePickerDialog(NoteEditActivity.this, (view1, h, mi) -> {
                remindTime = y + "-" + (m + 1) + "-" + d + " " + h + ":" + mi;
                Toast.makeText(NoteEditActivity.this, "提醒时间已设置", Toast.LENGTH_SHORT).show();
            }, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), true).show();
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void saveNoteData() {
        String title = etTitle.getText().toString().trim();
        String content = etContent.getText().toString();

        Log.d(TAG, "Saving note - userId: " + userId + ", title: " + title);

        if (TextUtils.isEmpty(title)) {
            Toast.makeText(this, "笔记标题不能为空", Toast.LENGTH_SHORT).show();
            return;
        }
        if (TextUtils.isEmpty(content)) {
            Toast.makeText(this, "笔记内容不能为空", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            SQLiteDatabase db = dbHelper.getWritableDatabase();
            ContentValues cv = new ContentValues();
            cv.put(DBHelper.COL_TITLE, title);
            cv.put(DBHelper.COL_CONTENT, content);
            cv.put(DBHelper.COL_TAG, selectedTag);
            cv.put(DBHelper.COL_REMIND_TIME, remindTime != null ? remindTime : "");
            cv.put(DBHelper.COL_TEXT_SIZE, textSize);
            String now = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(new Date());
            cv.put(DBHelper.COL_UPDATE_TIME, now);
            cv.put(DBHelper.COL_NOTE_USER_ID, userId);

            long result;
            if (noteId == -1) {
                cv.put(DBHelper.COL_CREATE_TIME, now);
                result = db.insert(DBHelper.TABLE_NOTE, null, cv);
                Log.d(TAG, "Insert result: " + result);
            } else {
                result = db.update(DBHelper.TABLE_NOTE, cv,
                        DBHelper.COL_NOTE_ID + "=?",
                        new String[]{String.valueOf(noteId)});
                Log.d(TAG, "Update result: " + result);
            }

            if (result != -1) {
                Toast.makeText(this, noteId == -1 ? "笔记保存成功" : "笔记更新成功", Toast.LENGTH_SHORT).show();
                setResult(RESULT_OK);
                finish();
            } else {
                Toast.makeText(this, "保存失败：数据库错误", Toast.LENGTH_LONG).show();
                Log.e(TAG, "Database insert/update failed");
            }
        } catch (Exception e) {
            Log.e(TAG, "saveNoteData error: ", e);
            Toast.makeText(this, "保存失败: " + e.getMessage(), Toast.LENGTH_LONG).show();
            e.printStackTrace();
        }
    }
}
