package com.example.eventorganizer;

import android.content.Context;
import android.graphics.Bitmap;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.journeyapps.barcodescanner.BarcodeEncoder;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link AttendeeQRCodeFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class AttendeeQRCodeFragment extends Fragment {

    ImageView qrCodePhoto;
    TextView nameTxt, emailTxt;
    String name, email, userId;

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;

    public AttendeeQRCodeFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment AttendeeQRCodeFragment.
     */
    // TODO: Rename and change types and number of parameters
    public static AttendeeQRCodeFragment newInstance(String param1, String param2) {
        AttendeeQRCodeFragment fragment = new AttendeeQRCodeFragment();
        Bundle args = new Bundle();
        args.putString(ARG_PARAM1, param1);
        args.putString(ARG_PARAM2, param2);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            mParam1 = getArguments().getString(ARG_PARAM1);
            mParam2 = getArguments().getString(ARG_PARAM2);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_attendee_q_r_code, container, false);

        nameTxt = view.findViewById(R.id.nameID);
        emailTxt = view.findViewById(R.id.emailID);
        qrCodePhoto = view.findViewById(R.id.qrCodeID);

        Context context = getActivity();

        SessionManager sessionManager = new SessionManager(context);
        userId = sessionManager.getUserID();
        name = sessionManager.getUserName();
        email = sessionManager.getUserEmail();

        nameTxt.setText(name);
        emailTxt.setText(email);

        generateQR(userId);


        // Inflate the layout for this fragment
        return view;
    }

    public void generateQR(String userId){
        MultiFormatWriter writer = new MultiFormatWriter();

        try {
            BitMatrix matrix = writer.encode(userId, BarcodeFormat.QR_CODE, 700, 700);
            BarcodeEncoder encoder = new BarcodeEncoder();

            Bitmap bitmap = encoder.createBitmap(matrix);
            qrCodePhoto.setImageBitmap(bitmap);

        } catch (WriterException e) {
            throw new RuntimeException(e);
        }

    }
}