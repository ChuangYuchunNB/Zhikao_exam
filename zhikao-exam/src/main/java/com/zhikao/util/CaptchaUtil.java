package com.zhikao.util;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.security.SecureRandom;

/**
 * 图形验证码工具：生成随机验证码文本及对应的 BufferedImage。
 */
public class CaptchaUtil {

    /** 去掉 0/O、1/I/L 等容易混淆的字符 */
    private static final String CHARS = "23456789ABCDEFGHJKLMNPQRSTUVWXYZ";
    private static final SecureRandom RANDOM = new SecureRandom();
    public static final int WIDTH = 112;
    public static final int HEIGHT = 40;

    private CaptchaUtil() {
    }

    public static String generateCode(int length) {
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(CHARS.charAt(RANDOM.nextInt(CHARS.length())));
        }
        return sb.toString();
    }

    public static BufferedImage createImage(String code) {
        BufferedImage image = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g.setColor(new Color(238, 242, 255));
        g.fillRect(0, 0, WIDTH, HEIGHT);

        for (int i = 0; i < 6; i++) {
            g.setColor(new Color(140 + RANDOM.nextInt(70), 160 + RANDOM.nextInt(70), 200 + RANDOM.nextInt(50)));
            g.drawLine(RANDOM.nextInt(WIDTH), RANDOM.nextInt(HEIGHT), RANDOM.nextInt(WIDTH), RANDOM.nextInt(HEIGHT));
        }
        for (int i = 0; i < 40; i++) {
            g.setColor(new Color(170 + RANDOM.nextInt(60), 180 + RANDOM.nextInt(50), 220 + RANDOM.nextInt(30)));
            g.fillOval(RANDOM.nextInt(WIDTH), RANDOM.nextInt(HEIGHT), 2, 2);
        }
        g.setFont(new Font("Arial", Font.BOLD, 26));
        int step = (WIDTH - 16) / code.length();
        for (int i = 0; i < code.length(); i++) {
            g.setColor(new Color(25 + RANDOM.nextInt(50), 45 + RANDOM.nextInt(60), 140 + RANDOM.nextInt(70)));
            double angle = (RANDOM.nextInt(41) - 20) * Math.PI / 180.0;
            int x = 10 + i * step;
            int y = 29 + RANDOM.nextInt(5) - 2;
            g.rotate(angle, x, y);
            g.drawString(String.valueOf(code.charAt(i)), x, y);
            g.rotate(-angle, x, y);
        }
        g.dispose();
        return image;
    }
}
