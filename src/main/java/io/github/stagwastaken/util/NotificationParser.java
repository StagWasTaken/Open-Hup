package io.github.stagwastaken.util;

import javax.xml.parsers.*;

import io.github.stagwastaken.structs.NotificationData;
import org.w3c.dom.*;
import java.io.*;
import java.util.*;

public class NotificationParser {
    public static List<NotificationData> parse(String xml) throws Exception {
        var doc = DocumentBuilderFactory.newInstance().newDocumentBuilder()
                .parse(new ByteArrayInputStream(("<root>" + xml + "</root>").getBytes()));

        List<NotificationData> notifications = new ArrayList<>();
        var root = doc.getDocumentElement();

        for (var n = root.getFirstChild(); n != null; n = n.getNextSibling()) {
            if (n instanceof Element e) {
                var nodes = e.getElementsByTagName("notification");

                for (int i = 0; i < nodes.getLength(); i++)
                    notifications.add(new NotificationData(e.getTagName(), nodes.item(i).getTextContent().trim(), System.currentTimeMillis()));
            }
        }

        return notifications;
    }
}
