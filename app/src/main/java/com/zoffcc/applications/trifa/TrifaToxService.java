package com.zoffcc.applications.trifa;

/**
 * Compatibility shim for native code that still looks up the original service class.
 */
public class TrifaToxService extends com.bvmdebu.nodexa.NodexaToxService
{
    public static void android_toxav_callback_call_cb_method(long friend_number, int audio_enabled, int video_enabled)
    {
        com.bvmdebu.nodexa.MainActivity.android_toxav_callback_call_cb_method(friend_number, audio_enabled, video_enabled);
    }

    public static void android_toxav_callback_video_receive_frame_pts_cb_method(long friend_number, long frame_width_px, long frame_height_px, long ystride, long ustride, long vstride, long pts)
    {
        com.bvmdebu.nodexa.MainActivity.android_toxav_callback_video_receive_frame_pts_cb_method(friend_number, frame_width_px, frame_height_px, ystride, ustride, vstride, pts);
    }

    public static void android_toxav_callback_video_receive_frame_cb_method(long friend_number, long frame_width_px, long frame_height_px, long ystride, long ustride, long vstride)
    {
        com.bvmdebu.nodexa.MainActivity.android_toxav_callback_video_receive_frame_cb_method(friend_number, frame_width_px, frame_height_px, ystride, ustride, vstride);
    }

    public static void android_toxav_callback_video_receive_frame_h264_cb_method(long friend_number, long buf_size)
    {
        com.bvmdebu.nodexa.MainActivity.android_toxav_callback_video_receive_frame_h264_cb_method(friend_number, buf_size);
    }

    public static void android_toxav_callback_call_state_cb_method(long friend_number, int a_TOXAV_FRIEND_CALL_STATE)
    {
        com.bvmdebu.nodexa.MainActivity.android_toxav_callback_call_state_cb_method(friend_number, a_TOXAV_FRIEND_CALL_STATE);
    }

    public static void android_toxav_callback_bit_rate_status_cb_method(long friend_number, long audio_bit_rate, long video_bit_rate)
    {
        com.bvmdebu.nodexa.MainActivity.android_toxav_callback_bit_rate_status_cb_method(friend_number, audio_bit_rate, video_bit_rate);
    }

    public static void android_toxav_callback_call_comm_cb_method(long friend_number, long a_TOXAV_CALL_COMM_INFO, long comm_number)
    {
        com.bvmdebu.nodexa.MainActivity.android_toxav_callback_call_comm_cb_method(friend_number, a_TOXAV_CALL_COMM_INFO, comm_number);
    }

    public static void android_toxav_callback_audio_receive_frame_pts_cb_method(long friend_number, long sample_count, int channels, long sampling_rate, long pts)
    {
        com.bvmdebu.nodexa.MainActivity.android_toxav_callback_audio_receive_frame_pts_cb_method(friend_number, sample_count, channels, sampling_rate, pts);
    }

    public static void android_toxav_callback_audio_receive_frame_cb_method(long friend_number, long sample_count, int channels, long sampling_rate)
    {
        com.bvmdebu.nodexa.MainActivity.android_toxav_callback_audio_receive_frame_cb_method(friend_number, sample_count, channels, sampling_rate);
    }

    public static void android_toxav_callback_group_audio_receive_frame_cb_method(long conference_number, long peer_number, long sample_count, int channels, long sampling_rate)
    {
        com.bvmdebu.nodexa.MainActivity.android_toxav_callback_group_audio_receive_frame_cb_method(conference_number, peer_number, sample_count, channels, sampling_rate);
    }

    public static void android_tox_callback_self_connection_status_cb_method(int a_TOX_CONNECTION)
    {
        com.bvmdebu.nodexa.MainActivity.android_tox_callback_self_connection_status_cb_method(a_TOX_CONNECTION);
    }

    public static void android_tox_callback_friend_name_cb_method(long friend_number, String friend_name, long length)
    {
        com.bvmdebu.nodexa.MainActivity.android_tox_callback_friend_name_cb_method(friend_number, friend_name, length);
    }

    public static void android_tox_callback_friend_status_message_cb_method(long friend_number, String status_message, long length)
    {
        com.bvmdebu.nodexa.MainActivity.android_tox_callback_friend_status_message_cb_method(friend_number, status_message, length);
    }

    public static void android_tox_callback_friend_status_cb_method(long friend_number, int a_TOX_USER_STATUS)
    {
        com.bvmdebu.nodexa.MainActivity.android_tox_callback_friend_status_cb_method(friend_number, a_TOX_USER_STATUS);
    }

    public static void android_tox_callback_friend_connection_status_cb_method(long friend_number, int a_TOX_CONNECTION)
    {
        com.bvmdebu.nodexa.MainActivity.android_tox_callback_friend_connection_status_cb_method(friend_number, a_TOX_CONNECTION);
    }

    public static void android_tox_callback_friend_typing_cb_method(long friend_number, final int typing)
    {
        com.bvmdebu.nodexa.MainActivity.android_tox_callback_friend_typing_cb_method(friend_number, typing);
    }

    public static void android_tox_callback_friend_read_receipt_message_v2_cb_method(final long friend_number, long ts_sec, byte[] msg_id)
    {
        com.bvmdebu.nodexa.MainActivity.android_tox_callback_friend_read_receipt_message_v2_cb_method(friend_number, ts_sec, msg_id);
    }

    public static void android_tox_callback_friend_read_receipt_cb_method(long friend_number, long message_id)
    {
        com.bvmdebu.nodexa.MainActivity.android_tox_callback_friend_read_receipt_cb_method(friend_number, message_id);
    }

    public static void android_tox_callback_friend_request_cb_method(String friend_public_key, String friend_request_message, long length)
    {
        com.bvmdebu.nodexa.MainActivity.android_tox_callback_friend_request_cb_method(friend_public_key, friend_request_message, length);
    }

    public static void android_tox_callback_friend_message_v2_cb_method(long friend_number, String friend_message, long length, long ts_sec, long ts_ms, byte[] raw_message, long raw_message_length)
    {
        com.bvmdebu.nodexa.MainActivity.android_tox_callback_friend_message_v2_cb_method(friend_number, friend_message, length, ts_sec, ts_ms, raw_message, raw_message_length);
    }

    public static void android_tox_callback_friend_lossless_packet_cb_method(long friend_number, byte[] data, long length)
    {
        com.bvmdebu.nodexa.MainActivity.android_tox_callback_friend_lossless_packet_cb_method(friend_number, data, length);
    }

    public static void android_tox_callback_friend_sync_message_v2_cb_method(long friend_number, long ts_sec, long ts_ms, byte[] raw_message, long raw_message_length, byte[] raw_data, long raw_data_length)
    {
        com.bvmdebu.nodexa.MainActivity.android_tox_callback_friend_sync_message_v2_cb_method(friend_number, ts_sec, ts_ms, raw_message, raw_message_length, raw_data, raw_data_length);
    }

    public static void android_tox_callback_friend_message_cb_method(long friend_number, int message_type, String friend_message, long length, byte[] msgV3hash_bin, long message_timestamp)
    {
        com.bvmdebu.nodexa.MainActivity.android_tox_callback_friend_message_cb_method(friend_number, message_type, friend_message, length, msgV3hash_bin, message_timestamp);
    }

    public static void android_tox_callback_file_recv_control_cb_method(long friend_number, long file_number, int a_TOX_FILE_CONTROL)
    {
        com.bvmdebu.nodexa.MainActivity.android_tox_callback_file_recv_control_cb_method(friend_number, file_number, a_TOX_FILE_CONTROL);
    }

    public static void android_tox_callback_file_chunk_request_cb_method(long friend_number, long file_number, long position, long length)
    {
        com.bvmdebu.nodexa.MainActivity.android_tox_callback_file_chunk_request_cb_method(friend_number, file_number, position, length);
    }

    public static void android_tox_callback_file_recv_cb_method(long friend_number, long file_number, int a_TOX_FILE_KIND, long file_size, String filename, long filename_length)
    {
        com.bvmdebu.nodexa.MainActivity.android_tox_callback_file_recv_cb_method(friend_number, file_number, a_TOX_FILE_KIND, file_size, filename, filename_length);
    }

    public static void android_tox_callback_file_recv_chunk_cb_method(long friend_number, long file_number, long position, byte[] data, long length)
    {
        com.bvmdebu.nodexa.MainActivity.android_tox_callback_file_recv_chunk_cb_method(friend_number, file_number, position, data, length);
    }

    public static void android_tox_log_cb_method(int a_TOX_LOG_LEVEL, String file, long line, String function, String message)
    {
        com.bvmdebu.nodexa.MainActivity.android_tox_log_cb_method(a_TOX_LOG_LEVEL, file, line, function, message);
    }

    public static void android_tox_callback_conference_connected_cb_method(long conference_number)
    {
        com.bvmdebu.nodexa.MainActivity.android_tox_callback_conference_connected_cb_method(conference_number);
    }

    public static void android_tox_callback_conference_invite_cb_method(final long friend_number, final int a_TOX_CONFERENCE_TYPE, final byte[] cookie_buffer, final long cookie_length)
    {
        com.bvmdebu.nodexa.MainActivity.android_tox_callback_conference_invite_cb_method(friend_number, a_TOX_CONFERENCE_TYPE, cookie_buffer, cookie_length);
    }

    public static void android_tox_callback_conference_message_cb_method(long conference_number, long peer_number, int a_TOX_MESSAGE_TYPE, String message_orig, long length)
    {
        com.bvmdebu.nodexa.MainActivity.android_tox_callback_conference_message_cb_method(conference_number, peer_number, a_TOX_MESSAGE_TYPE, message_orig, length);
    }

    public static void android_tox_callback_conference_title_cb_method(long conference_number, long peer_number, String title, long title_length)
    {
        com.bvmdebu.nodexa.MainActivity.android_tox_callback_conference_title_cb_method(conference_number, peer_number, title, title_length);
    }

    public static void android_tox_callback_conference_peer_name_cb_method(long conference_number, long peer_number, String name, long name_length)
    {
        com.bvmdebu.nodexa.MainActivity.android_tox_callback_conference_peer_name_cb_method(conference_number, peer_number, name, name_length);
    }

    public static void android_tox_callback_conference_peer_list_changed_cb_method(long conference_number)
    {
        com.bvmdebu.nodexa.MainActivity.android_tox_callback_conference_peer_list_changed_cb_method(conference_number);
    }

    public static void android_tox_callback_conference_namelist_change_cb_method(long conference_number, long peer_number, int a_TOX_CONFERENCE_STATE_CHANGE)
    {
        com.bvmdebu.nodexa.MainActivity.android_tox_callback_conference_namelist_change_cb_method(conference_number, peer_number, a_TOX_CONFERENCE_STATE_CHANGE);
    }

    public static void android_tox_callback_group_message_cb_method(long group_number, long peer_id, int a_TOX_MESSAGE_TYPE, String message_orig, long length, long message_id)
    {
        com.bvmdebu.nodexa.MainActivity.android_tox_callback_group_message_cb_method(group_number, peer_id, a_TOX_MESSAGE_TYPE, message_orig, length, message_id);
    }

    public static void android_tox_callback_group_private_message_cb_method(long group_number, long peer_id, int a_TOX_MESSAGE_TYPE, String message_orig, long length)
    {
        com.bvmdebu.nodexa.MainActivity.android_tox_callback_group_private_message_cb_method(group_number, peer_id, a_TOX_MESSAGE_TYPE, message_orig, length);
    }

    public static void android_tox_callback_group_privacy_state_cb_method(long group_number, final int a_TOX_GROUP_PRIVACY_STATE)
    {
        com.bvmdebu.nodexa.MainActivity.android_tox_callback_group_privacy_state_cb_method(group_number, a_TOX_GROUP_PRIVACY_STATE);
    }

    public static void android_tox_callback_group_invite_cb_method(long friend_number, final byte[] invite_data, final long invite_data_length, String group_name)
    {
        com.bvmdebu.nodexa.MainActivity.android_tox_callback_group_invite_cb_method(friend_number, invite_data, invite_data_length, group_name);
    }

    public static void android_tox_callback_group_peer_join_cb_method(long group_number, long peer_id)
    {
        com.bvmdebu.nodexa.MainActivity.android_tox_callback_group_peer_join_cb_method(group_number, peer_id);
    }

    public static void android_tox_callback_group_peer_exit_cb_method(long group_number, long peer_id, int a_Tox_Group_Exit_Type)
    {
        com.bvmdebu.nodexa.MainActivity.android_tox_callback_group_peer_exit_cb_method(group_number, peer_id, a_Tox_Group_Exit_Type);
    }

    public static void android_tox_callback_group_peer_name_cb_method(long group_number, long peer_id)
    {
        com.bvmdebu.nodexa.MainActivity.android_tox_callback_group_peer_name_cb_method(group_number, peer_id);
    }

    public static void android_tox_callback_group_join_fail_cb_method(long group_number, int a_Tox_Group_Join_Fail)
    {
        com.bvmdebu.nodexa.MainActivity.android_tox_callback_group_join_fail_cb_method(group_number, a_Tox_Group_Join_Fail);
    }

    public static void android_tox_callback_group_self_join_cb_method(long group_number)
    {
        com.bvmdebu.nodexa.MainActivity.android_tox_callback_group_self_join_cb_method(group_number);
    }

    public static void android_tox_callback_group_moderation_cb_method(long group_number, long source_peer_id, long target_peer_id, int a_Tox_Group_Mod_Event)
    {
        com.bvmdebu.nodexa.MainActivity.android_tox_callback_group_moderation_cb_method(group_number, source_peer_id, target_peer_id, a_Tox_Group_Mod_Event);
    }

    public static void android_tox_callback_group_connection_status_cb_method(long group_number, int a_TOX_GROUP_CONNECTION_STATUS)
    {
        com.bvmdebu.nodexa.MainActivity.android_tox_callback_group_connection_status_cb_method(group_number, a_TOX_GROUP_CONNECTION_STATUS);
    }

    public static void android_tox_callback_group_topic_cb_method(long group_number, long peer_id, String topic, long topic_length)
    {
        com.bvmdebu.nodexa.MainActivity.android_tox_callback_group_topic_cb_method(group_number, peer_id, topic, topic_length);
    }

    public static void android_tox_callback_group_custom_packet_cb_method(long group_number, long peer_id, final byte[] data, long length)
    {
        com.bvmdebu.nodexa.MainActivity.android_tox_callback_group_custom_packet_cb_method(group_number, peer_id, data, length);
    }

    public static void android_tox_callback_group_custom_private_packet_cb_method(long group_number, long peer_id, final byte[] data, long length)
    {
        com.bvmdebu.nodexa.MainActivity.android_tox_callback_group_custom_private_packet_cb_method(group_number, peer_id, data, length);
    }

}
