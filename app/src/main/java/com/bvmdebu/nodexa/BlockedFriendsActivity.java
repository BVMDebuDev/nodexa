package com.bvmdebu.nodexa;

import android.os.Bundle;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bvmdebu.sorm.NodexaDatabaseGlobalsNew;

import java.util.ArrayList;
import java.util.List;

public class BlockedFriendsActivity extends NodexaAppCompatActivity {

    private RecyclerView recyclerView;
    private BlockedFriendsAdapter adapter;
    private List<String> blockedPubkeys = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_blocked_friends);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        recyclerView = findViewById(R.id.blocked_friends_list);
        recyclerView.setBackgroundColor(Color.TRANSPARENT);
        recyclerView.setClipToPadding(false);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        
        adapter = new BlockedFriendsAdapter();
        recyclerView.setAdapter(adapter);

        loadBlockedFriends();
    }

    private void loadBlockedFriends() {
        blockedPubkeys.clear();
        try {
            List<NodexaDatabaseGlobalsNew> globals = NodexaToxService.orma.selectFromNodexaDatabaseGlobalsNew()
                .keyLike("blocked_friend_%")
                .toList();
            for (NodexaDatabaseGlobalsNew item : globals) {
                if ("true".equals(item.value)) {
                    String pubkey = item.key.substring("blocked_friend_".length());
                    blockedPubkeys.add(pubkey);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        adapter.notifyDataSetChanged();
    }

    private class BlockedFriendsAdapter extends RecyclerView.Adapter<BlockedFriendsAdapter.ViewHolder> {
        
        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_blocked_friend, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            final String pubkey = blockedPubkeys.get(position);
            String nickname = HelperFriend.get_friend_name_from_pubkey(pubkey);
            if (nickname == null || nickname.trim().isEmpty()) nickname = pubkey;
            holder.pubkeyText.setText(nickname);
            
            holder.itemView.setOnClickListener(v -> {
                android.content.Intent intent = new android.content.Intent(v.getContext(), FriendInfoActivity.class);
                intent.putExtra("friend_pubkey", pubkey);
                v.getContext().startActivity(intent);
            });

            holder.unblockBtn.setOnClickListener(v -> {
                HelperFriend.unblock_friend(pubkey);
                loadBlockedFriends();
            });
        }

        @Override
        public int getItemCount() {
            return blockedPubkeys.size();
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView pubkeyText;
            Button unblockBtn;

            ViewHolder(View itemView) {
                super(itemView);
                pubkeyText = itemView.findViewById(R.id.blocked_pubkey_text);
                unblockBtn = itemView.findViewById(R.id.unblock_button);
            }
        }
    }
}
