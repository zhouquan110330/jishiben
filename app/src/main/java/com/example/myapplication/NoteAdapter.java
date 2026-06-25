package com.example.myapplication;
import android.net.Uri;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;
/**
 * 笔记列表适配器
 * 作用：将List<Note>数据渲染到item_note条目布局
 * 回调接口OnNoteClickListener：把编辑/删除点击事件传递给MainActivity处理数据库操作
 */
public class NoteAdapter extends RecyclerView.Adapter<NoteAdapter.ViewHolder> {
    //存储全部笔记集合
    private List<Note> noteList;
    //页面回调监听对象
    private OnNoteClickListener listener;

    /**
     * 自定义点击回调接口
     * 适配器仅负责UI渲染，数据库逻辑交给首页Activity处理
     */
    public interface OnNoteClickListener {
        //编辑条目：传递条目下标
        void onEdit(int position);
        //删除条目：传递条目下标
        void onDelete(int position);
    }

    //构造方法：传入笔记数据和监听对象
    public NoteAdapter(List<Note> noteList, OnNoteClickListener listener) {
        this.noteList = noteList;
        this.listener = listener;
    }

    /**
     * 创建ViewHolder，加载item_note条目布局
     */
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        //填充条目布局
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_note, parent, false);
        return new ViewHolder(view);
    }

    /**
     * 绑定数据到控件，核心渲染逻辑
     * @param holder 条目控件缓存
     * @param position 当前条目下标
     */
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        //获取当前下标对应的笔记对象
        Note note = noteList.get(position);
        //基础文字赋值
        holder.tvTitle.setText(note.getTitle());
        holder.tvContent.setText(note.getContent());
        holder.tvTag.setText(note.getTag());
        holder.tvTime.setText("创建：" + note.getCreateTime());

        //判断是否存在提醒时间，无则隐藏提醒文字
        if (TextUtils.isEmpty(note.getRemindTime())) {
            holder.tvRemind.setVisibility(View.GONE);
        } else {
            holder.tvRemind.setVisibility(View.VISIBLE);
            holder.tvRemind.setText("提醒：" + note.getRemindTime());
        }

        //判断是否有配图，无图片隐藏ImageView
        String imgPath = note.getImagePath();
        if (!TextUtils.isEmpty(imgPath)) {
            holder.ivImage.setVisibility(View.VISIBLE);
            holder.ivImage.setImageURI(Uri.parse(imgPath));
        } else {
            holder.ivImage.setVisibility(View.GONE);
        }

        //绑定编辑删除按钮点击，回调给首页
        holder.btnEdit.setOnClickListener(v -> listener.onEdit(position));
        holder.btnDelete.setOnClickListener(v -> listener.onDelete(position));
    }

    //返回笔记总数量
    @Override
    public int getItemCount() {
        return noteList.size();
    }

    /**
     * ViewHolder缓存条目所有控件，避免重复findViewById，提升滑动性能
     */
    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvContent, tvTag, tvTime, tvRemind;
        ImageView ivImage;
        Button btnEdit, btnDelete;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            //一次性绑定条目所有控件
            tvTitle = itemView.findViewById(R.id.tv_title);
            tvContent = itemView.findViewById(R.id.tv_content);
            tvTag = itemView.findViewById(R.id.tv_tag);
            tvTime = itemView.findViewById(R.id.tv_time);
            tvRemind = itemView.findViewById(R.id.tv_remind);
            ivImage = itemView.findViewById(R.id.iv_note_image);
            btnEdit = itemView.findViewById(R.id.btn_edit);
            btnDelete = itemView.findViewById(R.id.btn_delete);
        }
    }
}