package bot;

import com.alibaba.fastjson2.JSON;
import com.github.nkinsp.telegram.bot.message.receive.JoinGroupMessage;
import com.github.nkinsp.telegram.bot.message.receive.ReceivedMessage;
import com.github.nkinsp.telegram.bot.message.send.*;
import com.github.nkinsp.telegram.bot.message.send.reply.InlineKeyboardButton;

/** Offline entry point for a GraalVM native-image smoke test. */
public class NativeSmoke {
    public static void main(String[] args) {
        var message = JSON.parseObject("""
                {"message":{"message_id":42,"photo":[{"file_id":"abc"}],
                 "reply_to_message":{"text":"hello"}}}
                """).getObject("message", ReceivedMessage.class);
        if (message.getId() != 42L || !"abc".equals(message.getPhoto().getFirst().getFileId())
                || !"hello".equals(message.getReplyMessage().getText())) {
            throw new AssertionError("Incoming message mapping failed");
        }
        var join = JSON.parseObject("""
                {"new_chat_member":{"status":"member","user":{"id":123}}}
                """, JoinGroupMessage.class);
        if (!"member".equals(join.getNewChat().getStatus()) || join.getNewChat().getUser() == null) {
            throw new AssertionError("Member mapping failed");
        }
        var button = new InlineKeyboardButton().setCallbackData("ok");
        if (!"ok".equals(JSON.parseObject(JSON.toJSONString(button)).getString("callback_data"))) {
            throw new AssertionError("Keyboard mapping failed");
        }
        for (var type : new Class<?>[]{TextMessage.class, MdTextMessage.class, VideoMessage.class,
                ImageMessage.class, ImageGroupMessage.class, CaptionEditMessage.class,
                ReplyMarkupEditMessage.class, TextEditMessage.class}) {
            if (!type.isInstance(IMessage.of(type))) {
                throw new AssertionError(type);
            }
        }
        System.out.println("NativeSmoke OK");
    }
}
