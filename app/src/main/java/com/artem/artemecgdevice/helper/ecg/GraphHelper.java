package com.artem.artemecgdevice.helper.ecg;

import android.content.Context;
import android.content.res.AssetManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.util.Base64;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

/***
 *Created By Ankit
 **/
public class GraphHelper {
    public static String mergeWithGraph(String imageBase, Context context) {
        Bitmap bgGraph = getBitmapFromAssets("bg_graph_full_size.png", context);
        byte[] decodedPngGraph = Base64.decode(imageBase.replace("data:image/png;base64,", ""), Base64.DEFAULT);
        Bitmap pngGraphBitmap = BitmapFactory.decodeByteArray(decodedPngGraph, 0, decodedPngGraph.length);
        return convertBitmapToBase64(overlayBitmaps(bgGraph, pngGraphBitmap), Bitmap.CompressFormat.JPEG);
    }

    public static String mergeWithStripGraph(String imageBase, Context context) {
        Bitmap bgGraph = getBitmapFromAssets("strip_bg.jpg", context);
        byte[] decodedPngGraph = Base64.decode(imageBase.replace("data:image/png;base64,", ""), Base64.DEFAULT);
        Bitmap pngGraphBitmap = BitmapFactory.decodeByteArray(decodedPngGraph, 0, decodedPngGraph.length);
        return convertBitmapToBase64(overlayBitmaps(bgGraph, pngGraphBitmap), Bitmap.CompressFormat.JPEG);
    }

    public static Bitmap getBitmapFromAssets(String fileName, Context context) {
        AssetManager assetManager = context.getAssets();

        InputStream istr = null;
        try {
            istr = assetManager.open(fileName);
            Bitmap bitmap = BitmapFactory.decodeStream(istr);
            istr.close();
            return bitmap;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }


    }

    public static Bitmap convertBase64ToBitmap(String base64, Bitmap.CompressFormat compressFormat) {
        byte[] decodedPngGraph = Base64.decode(base64.replace("data:image/png;base64,", ""), Base64.DEFAULT);
        Bitmap bitMapPng = BitmapFactory.decodeByteArray(decodedPngGraph, 0, decodedPngGraph.length);
        bitMapPng.compress(compressFormat, 100, new ByteArrayOutputStream());
        return bitMapPng;
    }

    public static String convertBitmapToBase64(Bitmap bitmap, Bitmap.CompressFormat compressFormat) {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        bitmap.compress(compressFormat, 100, outputStream);
        return Base64.encodeToString(outputStream.toByteArray(), Base64.DEFAULT);
    }

    public static Bitmap overlayBitmaps(Bitmap back, Bitmap front) {
        Bitmap result = Bitmap.createBitmap(back.getWidth(), back.getHeight(), back.getConfig());
        Canvas canvas = new Canvas(result);
        int widthBack = back.getWidth();
        int widthFront = front.getWidth();
        float move = (widthBack - widthFront) / 2;
        canvas.drawBitmap(back, 0f, 0f, null);
        canvas.drawBitmap(front, move, move, null);
        return result;
    }

}
