package com.sam.flipcart.services;
import java.io.*;
import java.util.Base64;
import jakarta.servlet.http.Cookie;

public class CookieUtil {
    public static String serialize(Object object) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ObjectOutputStream os = new ObjectOutputStream(out);
        os.writeObject(object);
        return Base64.getEncoder().encodeToString(out.toByteArray());
    }

    public static <T> T deserialize(Cookie cookie, Class<T> cls) throws IOException, ClassNotFoundException {
        byte[] data = Base64.getDecoder().decode(cookie.getValue());
        ObjectInputStream is = new ObjectInputStream(new ByteArrayInputStream(data));
        return cls.cast(is.readObject());
    }
}
