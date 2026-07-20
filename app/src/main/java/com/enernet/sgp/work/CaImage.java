package com.enernet.sgp.work;

import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Matrix;
import android.media.ExifInterface;
import android.util.Log;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

public class CaImage {
    public static int exifOrientationToDegrees(int exifOrientation){
        if (exifOrientation == ExifInterface.ORIENTATION_ROTATE_90) {
            Log.i("degree", "degree is 90");
            return 90;
        }
        else if (exifOrientation == ExifInterface.ORIENTATION_ROTATE_180) {
            Log.i("degree", "degree is 180");
            return 180;
        }
        else if (exifOrientation == ExifInterface.ORIENTATION_ROTATE_270) {
            Log.i("degree", "degree is 270");
            return 270;
        }

        Log.i("degree", "degree is 0");
        return 0;
    }

    public static Bitmap getRotatedBitmap(Bitmap bitmap, int degrees) {
        if (bitmap == null) return null;
        if (degrees == 0) return bitmap;

        Matrix m = new Matrix();
        m.setRotate(degrees, (float) bitmap.getWidth() / 2, (float) bitmap.getHeight() / 2);

        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), m, true);
    }

    public static Bitmap bitmapEncode(Bitmap input, String strPathNamePhoto) {
        try {
            ExifInterface exif = new ExifInterface(strPathNamePhoto);
            int exifOrientation = exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
            int exifDegree = CaImage.exifOrientationToDegrees(exifOrientation);
            input = CaImage.getRotatedBitmap(input, exifDegree);
           // Log.i("Bitmap", "Image rotated");
        }
        catch (IOException e) {
            Log.i("Bitmap", "Error: " + e);
            Log.i("Bitmap", "Can't Rotate");
        }

        int Width = input.getWidth();
        int Height = input.getHeight();

        while (Width > 1600 || Height > 1600){
            Width = Width/2;
            Height = Height/2;
            input = Bitmap.createScaledBitmap(input, Width, Height, true);
        }

        return input;
    }

    public static Bitmap createQrCode(String contents) {
        Bitmap bitmap = null;

        try {
            QRCodeWriter qrCodeWriter = new QRCodeWriter();
            bitmap = toBitmap(qrCodeWriter.encode(contents, BarcodeFormat.QR_CODE, 300, 300));
        } catch (WriterException e) {
            e.printStackTrace();
        }

        return bitmap;
    }

    private static Bitmap toBitmap(BitMatrix matrix) {
        int height = matrix.getHeight();
        int width = matrix.getWidth();
        Bitmap bmp = Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565);
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                bmp.setPixel(x, y, matrix.get(x, y) ? Color.BLACK : Color.WHITE);
            }
        }
        return bmp;
    }

}
