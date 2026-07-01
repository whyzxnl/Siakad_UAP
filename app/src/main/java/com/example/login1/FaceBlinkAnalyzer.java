package com.example.login1;

import android.annotation.SuppressLint;
import android.media.Image;
import androidx.annotation.NonNull;
import androidx.camera.core.ImageAnalysis;
import androidx.camera.core.ImageProxy;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.face.Face;
import com.google.mlkit.vision.face.FaceDetection;
import com.google.mlkit.vision.face.FaceDetector;
import com.google.mlkit.vision.face.FaceDetectorOptions;
import java.util.List;

public class FaceBlinkAnalyzer implements ImageAnalysis.Analyzer {


    public interface BlinkListener {
        void onBlinkDetected();
    }

    private final FaceDetector faceDetector;
    private final BlinkListener listener;


    private boolean eyesWereOpen = false;
    private volatile boolean isDetecting = false;


    public FaceBlinkAnalyzer(BlinkListener listener) {
        this.listener = listener;


        FaceDetectorOptions options = new FaceDetectorOptions.Builder()
                .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
                .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_ALL)
                .build();

        this.faceDetector = FaceDetection.getClient(options);
    }

    @Override
    @SuppressLint("UnsafeOptInUsageError")
    public void analyze(@NonNull ImageProxy imageProxy) {
        Image mediaImage = imageProxy.getImage();


        if (mediaImage == null || isDetecting) {
            imageProxy.close();
            return;
        }

        InputImage image = InputImage.fromMediaImage(mediaImage, imageProxy.getImageInfo().getRotationDegrees());

        faceDetector.process(image)
                .addOnSuccessListener(new OnSuccessListener<List<Face>>() {
                    @Override
                    public void onSuccess(List<Face> faces) {
                        if (faces.isEmpty()) {

                            eyesWereOpen = false;
                            return;
                        }

                        Face face = faces.get(0);

                        float leftEyeOpenProb = (face.getLeftEyeOpenProbability() != null) ? face.getLeftEyeOpenProbability() : 0.0f;
                        float rightEyeOpenProb = (face.getRightEyeOpenProbability() != null) ? face.getRightEyeOpenProbability() : 0.0f;


                        if (leftEyeOpenProb > 0.7 && rightEyeOpenProb > 0.7) {
                            eyesWereOpen = true;
                        }


                        if (eyesWereOpen && leftEyeOpenProb < 0.3 && rightEyeOpenProb < 0.3) {

                            eyesWereOpen = false;
                            isDetecting = true;
                            listener.onBlinkDetected();
                        }
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        // Error...
                    }
                })
                .addOnCompleteListener(task -> {

                    imageProxy.close();
                });
    }
}