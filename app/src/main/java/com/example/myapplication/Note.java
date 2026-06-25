package com.example.myapplication;
/**
 * 笔记实体类
 * 映射数据库note表全部字段，用于存储单条笔记完整数据
 * 适配器、首页、编辑页统一使用该实体传递数据
 */
public class Note {
    //笔记唯一ID
    private int id;
    //笔记标题
    private String title;
    //笔记正文
    private String content;
    //创建时间
    private String createTime;
    //修改时间
    private String updateTime;
    //分类标签
    private String tag;
    //配图本地路径
    private String imagePath;
    //定时提醒时间
    private String remindTime;
    //文字字号
    private int textSize;
    //文字颜色数值
    private int textColor;
    //归属用户ID，关联user表
    private int userId;

    //全参构造方法：数据库查询完成后封装数据使用
    public Note(int id, String title, String content, String createTime, String updateTime,
                String tag, String imagePath, String remindTime, int textSize, int textColor, int userId) {
        this.id = id;
        this.title = title;
        this.content = content;
        this.createTime = createTime;
        this.updateTime = updateTime;
        this.tag = tag;
        this.imagePath = imagePath;
        this.remindTime = remindTime;
        this.textSize = textSize;
        this.textColor = textColor;
        this.userId = userId;
    }

    // Getter、Setter：提供外部页面读写字段入口
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public String getCreateTime() { return createTime; }
    public void setCreateTime(String createTime) { this.createTime = createTime; }
    public String getUpdateTime() { return updateTime; }
    public void setUpdateTime(String updateTime) { this.updateTime = updateTime; }
    public String getTag() { return tag; }
    public void setTag(String tag) { this.tag = tag; }
    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }
    public String getRemindTime() { return remindTime; }
    public void setRemindTime(String remindTime) { this.remindTime = remindTime; }
    public int getTextSize() { return textSize; }
    public void setTextSize(int textSize) { this.textSize = textSize; }
    public int getTextColor() { return textColor; }
    public void setTextColor(int textColor) { this.textColor = textColor; }
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
}