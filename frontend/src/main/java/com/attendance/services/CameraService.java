package com.attendance.services;

import org.opencv.core.*;
import org.opencv.imgcodecs.Imgcodecs;
import org.opencv.imgproc.Imgproc;
import org.opencv.objdetect.CascadeClassifier;
import org.opencv.videoio.VideoCapture;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferByte;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.Base64;

public class CameraService {
    private VideoCapture capture;
    private boolean isRunning = false;
    private CascadeClassifier faceCascade;

    public CameraService() {
        // Native library is loaded in Main.java
        loadCascadeClassifier();
    }

    private void loadCascadeClassifier() {
        try {
            InputStream is = getClass().getResourceAsStream("/haarcascade_frontalface_alt.xml");
            if (is == null) {
                System.err.println("Error: Could not find cascade classifier resource");
                return;
            }

            File tempFile = File.createTempFile("haarcascade", ".xml");
            tempFile.deleteOnExit();
            
            FileOutputStream os = new FileOutputStream(tempFile);
            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = is.read(buffer)) != -1) {
                os.write(buffer, 0, bytesRead);
            }
            is.close();
            os.close();

            faceCascade = new CascadeClassifier(tempFile.getAbsolutePath());
            if (faceCascade.empty()) {
                System.err.println("Error: Failed to load cascade classifier");
            } else {
                System.out.println("Cascade classifier loaded successfully");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void startCamera(int deviceIndex) {
        capture = new VideoCapture(deviceIndex);
        if (!capture.isOpened()) {
            System.err.println("Error: Could not open camera");
            return;
        }
        isRunning = true;
    }

    public void stopCamera() {
        isRunning = false;
        if (capture != null && capture.isOpened()) {
            capture.release();
        }
    }

    public Mat captureFrame() {
        Mat frame = new Mat();
        if (capture != null && capture.isOpened()) {
            capture.read(frame);
        }
        return frame;
    }

    public void detectAndDrawFaces(Mat frame) {
        if (faceCascade == null || frame.empty()) return;

        MatOfRect faces = new MatOfRect();
        Mat grayFrame = new Mat();
        Imgproc.cvtColor(frame, grayFrame, Imgproc.COLOR_BGR2GRAY);
        Imgproc.equalizeHist(grayFrame, grayFrame);

        faceCascade.detectMultiScale(grayFrame, faces, 1.1, 3, 0, new Size(30, 30), new Size());

        Rect[] facesArray = faces.toArray();
        for (Rect face : facesArray) {
            Imgproc.rectangle(frame, face.tl(), face.br(), new Scalar(0, 255, 0), 2);
        }
    }

    public String encodeFrameToBase64(Mat frame) {
        if (frame.empty()) return null;
        MatOfByte buffer = new MatOfByte();
        Imgcodecs.imencode(".jpg", frame, buffer);
        return Base64.getEncoder().encodeToString(buffer.toArray());
    }

    public BufferedImage matToBufferedImage(Mat m) {
        if (m.empty()) return null;
        int type = BufferedImage.TYPE_BYTE_GRAY;
        if (m.channels() > 1) {
            type = BufferedImage.TYPE_3BYTE_BGR;
        }
        int bufferSize = m.channels() * m.cols() * m.rows();
        byte[] b = new byte[bufferSize];
        m.get(0, 0, b); // get all the pixels
        BufferedImage image = new BufferedImage(m.cols(), m.rows(), type);
        final byte[] targetPixels = ((DataBufferByte) image.getRaster().getDataBuffer()).getData();
        System.arraycopy(b, 0, targetPixels, 0, b.length);
        return image;
    }
    
    public boolean isRunning() {
        return isRunning;
    }
}
