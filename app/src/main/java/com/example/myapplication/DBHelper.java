package com.example.myapplication;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
/**
 * SQLite数据库操作工具类
 * 继承系统提供SQLiteOpenHelper，统一管理数据库创建、版本升级
 * 数据库文件名：notepad.db  版本号6
 * 三张数据表：user用户表、note笔记表、app_config配置表
 * 外部所有页面统一实例该类获取读写数据库对象
 */
public class DBHelper extends SQLiteOpenHelper {
    //用户表扩展字段常量
    public static final String COL_PHONE = "phone";
    public static final String COL_REGISTER_TIME = "register_time";
    public static final String COL_AVATAR_PATH = "avatar_path";
    //数据库基础配置常量
    private static final String DB_NAME = "notepad.db"; //数据库文件名称
    private static final int DB_VERSION = 6; //数据库迭代版本，新增字段则升级

    //用户表常量定义
    public static final String TABLE_USER = "user";
    public static final String COL_USER_ID = "_id";//用户自增主键
    public static final String COL_USERNAME = "username";//登录用户名（唯一）
    public static final String COL_PASSWORD = "password";//登录密码

    //笔记表常量定义
    public static final String TABLE_NOTE = "note";
    public static final String COL_NOTE_ID = "_id";//笔记主键
    public static final String COL_TITLE = "title";//笔记标题
    public static final String COL_CONTENT = "content";//笔记正文
    public static final String COL_CREATE_TIME = "create_time";//创建时间
    public static final String COL_UPDATE_TIME = "update_time";//修改时间
    public static final String COL_TAG = "tag";//分类标签
    public static final String COL_IMAGE_PATH = "image_path";//配图路径
    public static final String COL_NOTE_USER_ID = "user_id";//所属用户ID，关联user表
    public static final String COL_REMIND_TIME = "remind_time";//定时提醒时间
    public static final String COL_TEXT_SIZE = "text_size";//文字字号
    public static final String COL_TEXT_COLOR = "text_color";//文字颜色

    //系统配置表
    public static final String TABLE_CONFIG = "app_config";
    public static final String COL_CONFIG_ID = "_id";
    public static final String COL_BG_PATH = "bg_path";

    //构造方法：传入上下文，初始化数据库名称与版本
    public DBHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    /**
     * 数据库首次安装/不存在时自动执行
     * 功能：创建三张数据表，设置字段约束、默认值
     * @param db 可执行SQL数据库操作对象
     */
    @Override
    public void onCreate(SQLiteDatabase db) {
        try {
            //1、创建用户表，username设置唯一约束，防止重名注册
            String createUser = "CREATE TABLE " + TABLE_USER + "("
                    + COL_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + COL_USERNAME + " TEXT UNIQUE,"
                    + COL_PASSWORD + " TEXT,"
                    + COL_PHONE + " TEXT UNIQUE,"
                    + COL_REGISTER_TIME + " TEXT,"
                    + COL_AVATAR_PATH + " TEXT)";
            db.execSQL(createUser);

            //2、创建笔记表，设置标签、字号、默认值
            String createNote = "CREATE TABLE " + TABLE_NOTE + "("
                    + COL_NOTE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + COL_TITLE + " TEXT,"
                    + COL_CONTENT + " TEXT,"
                    + COL_CREATE_TIME + " TEXT,"
                    + COL_UPDATE_TIME + " TEXT,"
                    + COL_TAG + " TEXT DEFAULT '未分类',"
                    + COL_IMAGE_PATH + " TEXT,"
                    + COL_REMIND_TIME + " TEXT,"
                    + COL_TEXT_SIZE + " INTEGER DEFAULT 16,"
                    + COL_TEXT_COLOR + " INTEGER DEFAULT -16777216,"
                    + COL_NOTE_USER_ID + " INTEGER)";
            db.execSQL(createNote);

            //3、创建全局配置表，插入一条空白默认数据
            String createConfig = "CREATE TABLE " + TABLE_CONFIG + "("
                    + COL_CONFIG_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + COL_BG_PATH + " TEXT)";
            db.execSQL(createConfig);
            db.execSQL("INSERT INTO " + TABLE_CONFIG + "(" + COL_BG_PATH + ") VALUES(NULL)");
        } catch (Exception e) {
            //捕获建表异常，打印日志方便调试
            e.printStackTrace();
        }
    }

    /**
     * 数据库版本升级回调方法
     * 当新版本号大于旧版本时执行，增量新增字段，不删除原有数据
     * @param db 数据库操作对象
     * @param oldVersion 旧版本
     * @param newVersion 新版本
     */
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        try {
            //版本2：笔记新增更新时间、标签字段
            if (oldVersion < 2) {
                db.execSQL("ALTER TABLE " + TABLE_NOTE + " ADD COLUMN " + COL_UPDATE_TIME + " TEXT;");
                db.execSQL("ALTER TABLE " + TABLE_NOTE + " ADD COLUMN " + COL_TAG + " TEXT DEFAULT '未分类';");
            }
            //版本3：笔记新增图片路径字段
            if (oldVersion < 3) {
                db.execSQL("ALTER TABLE " + TABLE_NOTE + " ADD COLUMN " + COL_IMAGE_PATH + " TEXT;");
            }
            //版本4：新增提醒、字号、颜色，创建配置表
            if (oldVersion < 4) {
                db.execSQL("ALTER TABLE " + TABLE_NOTE + " ADD COLUMN " + COL_REMIND_TIME + " TEXT;");
                db.execSQL("ALTER TABLE " + TABLE_NOTE + " ADD COLUMN " + COL_TEXT_SIZE + " INTEGER DEFAULT 16;");
                db.execSQL("ALTER TABLE " + TABLE_NOTE + " ADD COLUMN " + COL_TEXT_COLOR + " INTEGER DEFAULT -16777216;");
                db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_CONFIG + "("
                        + COL_CONFIG_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                        + COL_BG_PATH + " TEXT)");
                db.execSQL("INSERT OR IGNORE INTO " + TABLE_CONFIG + "(" + COL_BG_PATH + ") VALUES(NULL)");
            }
            //版本5：用户新增手机号
            if (oldVersion < 5) {
                db.execSQL("ALTER TABLE " + TABLE_USER + " ADD COLUMN " + COL_PHONE + " TEXT;");
            }
            //版本6：用户新增注册时间、头像路径
            if (oldVersion < 6) {
                db.execSQL("ALTER TABLE " + TABLE_USER + " ADD COLUMN " + COL_REGISTER_TIME + " TEXT;");
                db.execSQL("ALTER TABLE " + TABLE_USER + " ADD COLUMN " + COL_AVATAR_PATH + " TEXT;");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}