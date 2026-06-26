package com.qrsignin.util;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 二维码工具类
 *
 * 【核心原理】二维码（QR Code）是什么？
 *
 * 二维码是一种用黑白像素矩阵来编码信息的图形。
 * 本质上，它就是一段文本（URL）的可视化编码。
 *
 * 生成流程：
 *   文本(URL) → QR编码算法 → 二维矩阵(BitMatrix) → 图像(BufferedImage) → 输出
 *
 * 我们使用的库是 Google 的 ZXing（"Zebra Crossing"的缩写），
 * 它是最主流的Java二维码生成/识别库。
 *
 * 【本项目中的二维码用途】
 * 教师发起签到 → 服务器生成一个包含签到URL的二维码
 * URL格式：http://服务器地址/QRSignIn/sign?token=xxxxx
 * 学生用手机扫描这个二维码 → 浏览器打开签到页面 → 输入学号 → 完成签到
 *
 * 【安全设计】Token 令牌机制
 * - 每次签到会话有唯一的随机token
 * - token 被编码到二维码的URL中
 * - 不知道token就无法访问签到页面
 * - 签到结束后，即使二维码图片还在，token对应的会话已关闭，无法再签到
 */
public class QRCodeUtil {

    /**
     * 生成签到的唯一Token
     *
     * 使用 UUID.randomUUID() 生成一个128位的随机标识符。
     * UUID的碰撞概率极低（约2^122分之1），可以认为不会重复。
     *
     * 为什么不用自增ID？
     *   1. 自增ID可预测（知道第5个，就能猜出第6个），容易被伪造
     *   2. UUID不可预测，无法通过一个token推断出其他token
     */
    public static String generateToken() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    /**
     * 将文本内容生成为二维码图片（BufferedImage）
     *
     * @param content 要编码到二维码中的文本（本项目中是签到URL）
     * @param width   二维码宽度（像素）
     * @param height  二维码高度（像素）
     * @return BufferedImage 二维码图片对象
     *
     * 【ZXing生成流程详解】
     * 1. QRCodeWriter：ZXing的二维码编码器
     * 2. encode()：将文本编码为BitMatrix（比特矩阵）
     *    - BitMatrix是一个二维boolean数组，true=黑色模块，false=白色模块
     * 3. MatrixToImageWriter.toBufferedImage()：将BitMatrix转换为可显示的图像
     *    - true的位置画黑色像素，false的位置画白色像素
     */
    public static BufferedImage generateQRCodeImage(String content, int width, int height)
            throws WriterException, IOException {

        // 设置二维码的编码参数
        Map<EncodeHintType, Object> hints = new HashMap<>();

        // 字符编码：UTF-8，支持中文
        hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");

        // 纠错等级：H（最高，约30%的容错率）
        // 纠错等级越高，二维码能容忍的损坏越大，但存储密度越低
        // 等级：L(7%) < M(15%) < Q(25%) < H(30%)
        hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.H);

        // 边距：二维码周围的留白区域（单位：模块数）
        hints.put(EncodeHintType.MARGIN, 1);

        // 核心编码：将内容编码为比特矩阵
        QRCodeWriter qrCodeWriter = new QRCodeWriter();
        BitMatrix bitMatrix = qrCodeWriter.encode(content, BarcodeFormat.QR_CODE,
                width, height, hints);

        // 将比特矩阵转换为图像
        return MatrixToImageWriter.toBufferedImage(bitMatrix);
    }

    /**
     * 将二维码图片转换为Base64编码字符串
     *
     * 【为什么需要Base64？】
     * Servlet通常返回HTML/JSON等文本格式，无法直接在响应中嵌入二进制图片。
     * Base64将二进制图片编码为ASCII字符串，可以直接嵌入HTML的<img>标签中：
     *   <img src="data:image/png;base64,iVBORw0KGgo..." />
     *
     * 这样Servlet只需要返回一个字符串，前端就能直接显示二维码图片，
     * 不需要额外的图片请求，减少了HTTP交互次数。
     */
    public static String generateQRCodeBase64(String content, int width, int height)
            throws WriterException, IOException {

        // 生成二维码图片
        BufferedImage image = generateQRCodeImage(content, width, height);

        // 将图片写入字节数组
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(image, "PNG", baos);
        byte[] imageBytes = baos.toByteArray();

        // Base64编码
        return Base64.getEncoder().encodeToString(imageBytes);
    }
}
