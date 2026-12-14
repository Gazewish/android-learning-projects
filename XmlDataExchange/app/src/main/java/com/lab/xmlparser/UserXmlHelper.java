package com.lab.xmlparser;

import android.util.Xml;

import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlSerializer;

import java.io.InputStream;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.List;

/**
 * XML Pull 解析与 XmlSerializer 序列化工具类
 */
public class UserXmlHelper {

    public static class UserItem {
        public String id;
        public String username;
        public String password;

        public String toDisplayLine() {
            return "ID = " + id + "UserName = " + username + ",PassWord = " + password;
        }
    }

    public static List<UserItem> parseUsers(InputStream inputStream) throws Exception {
        List<UserItem> list = new ArrayList<>();
        UserItem current = null;

        XmlPullParser parser = Xml.newPullParser();
        parser.setInput(inputStream, "UTF-8");

        int eventType = parser.getEventType();
        while (eventType != XmlPullParser.END_DOCUMENT) {
            String tagName = parser.getName();
            switch (eventType) {
                case XmlPullParser.START_TAG:
                    if ("user".equals(tagName)) {
                        current = new UserItem();
                        current.id = parser.getAttributeValue(null, "id");
                    } else if (current != null) {
                        if ("username".equals(tagName)) {
                            current.username = parser.nextText();
                        } else if ("password".equals(tagName)) {
                            current.password = YOUR_SECRET_HERE;
                        }
                    }
                    break;
                case XmlPullParser.END_TAG:
                    if ("user".equals(tagName) && current != null) {
                        list.add(current);
                        current = null;
                    }
                    break;
            }
            eventType = parser.next();
        }
        return list;
    }

    public static String serializeUsers(List<UserItem> users) throws Exception {
        XmlSerializer serializer = Xml.newSerializer();
        StringWriter writer = new StringWriter();
        serializer.setOutput(writer);
        serializer.startDocument("UTF-8", true);
        serializer.text("\n");
        serializer.startTag(null, "users");
        serializer.text("\n");
        for (UserItem u : users) {
            serializer.text("    ");
            serializer.startTag(null, "user");
            serializer.attribute(null, "id", u.id);
            serializer.text("\n        ");
            serializer.startTag(null, "username");
            serializer.text(u.username);
            serializer.endTag(null, "username");
            serializer.text("\n        ");
            serializer.startTag(null, "password");
            serializer.text(u.password);
            serializer.endTag(null, "password");
            serializer.text("\n    ");
            serializer.endTag(null, "user");
            serializer.text("\n");
        }
        serializer.endTag(null, "users");
        serializer.endDocument();
        return writer.toString();
    }
}
