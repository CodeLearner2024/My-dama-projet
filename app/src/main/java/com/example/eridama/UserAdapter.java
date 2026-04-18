package com.example.eridama;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class UserAdapter extends RecyclerView.Adapter<UserAdapter.UserViewHolder> {
    
    private List<User> userList;
    private OnUserActionListener listener;
    
    public interface OnUserActionListener {
        void onEditUser(User user);
        void onDeleteUser(User user);
    }
    
    public UserAdapter(List<User> userList, OnUserActionListener listener) {
        this.userList = userList != null ? userList : new ArrayList<User>();
        this.listener = listener;
    }
    
    @NonNull
    @Override
    public UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.user_item, parent, false);
        return new UserViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull UserViewHolder holder, int position) {
        if (userList == null || userList.isEmpty() || position >= userList.size()) {
            return;
        }
        
        User user = userList.get(position);
        if (user == null) {
            return;
        }
        
        holder.nameTextView.setText(user.getName() != null ? user.getName() : "");
        holder.codeTextView.setText(user.getCode() != null ? user.getCode() : "");
        
        holder.editButton.setOnClickListener(v -> {
            if (listener != null && user != null) {
                listener.onEditUser(user);
            }
        });
        
        holder.deleteButton.setOnClickListener(v -> {
            if (listener != null && user != null) {
                listener.onDeleteUser(user);
            }
        });
    }
    
    @Override
    public int getItemCount() {
        return userList != null ? userList.size() : 0;
    }
    
    public void updateUsers(List<User> newUsers) {
        this.userList = newUsers != null ? newUsers : new ArrayList<User>();
        notifyDataSetChanged();
    }
    
    static class UserViewHolder extends RecyclerView.ViewHolder {
        TextView nameTextView;
        TextView codeTextView;
        ImageButton editButton;
        ImageButton deleteButton;
        
        public UserViewHolder(@NonNull View itemView) {
            super(itemView);
            nameTextView = itemView.findViewById(R.id.nameTextView);
            codeTextView = itemView.findViewById(R.id.codeTextView);
            editButton = itemView.findViewById(R.id.editButton);
            deleteButton = itemView.findViewById(R.id.deleteButton);
        }
    }
}
