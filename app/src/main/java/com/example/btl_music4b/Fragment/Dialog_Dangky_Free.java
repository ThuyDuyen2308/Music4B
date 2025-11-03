package com.example.btl_music4b.Fragment;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.util.Patterns;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDialogFragment;

import com.example.btl_music4b.Model.ResponseModel;
import com.example.btl_music4b.R;
import com.example.btl_music4b.Service_API.APIService;
import com.example.btl_music4b.Service_API.Dataservice;
import com.google.android.material.textfield.TextInputLayout;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class Dialog_Dangky_Free extends AppCompatDialogFragment {

    TextInputLayout tk, mk, emaildangky;
    Button btnDangKy;              // KHÔNG còn btn Lấy mã
    ImageView imgclose;
    private ExampleDialogListener listener;

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        LayoutInflater inflater = getActivity().getLayoutInflater();
        View view = inflater.inflate(R.layout.dialog_dang_ky_free, null);

        tk          = view.findViewById(R.id.edttaikhoan);
        mk          = view.findViewById(R.id.edtmatkhau);
        emaildangky = view.findViewById(R.id.emaildangky);
        btnDangKy   = view.findViewById(R.id.btndangKy);
        imgclose    = view.findViewById(R.id.imageClose);

        btnDangKy.setOnClickListener(v -> {
            String taikhoan = getText(tk);
            String matkhau  = getText(mk);
            String email    = getText(emaildangky);

            if (taikhoan.length() < 6 || taikhoan.length() > 25) {
                toast("Độ dài tài khoản từ 6 → 25 ký tự");
                return;
            }
            if (matkhau.length() < 6 || matkhau.length() > 36) {
                toast("Độ dài mật khẩu từ 6 → 36 ký tự");
                return;
            }
            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                toast("Email không hợp lệ");
                return;
            }

            // (tùy chọn) Kiểm tra tài khoản đã tồn tại chưa, nếu OK thì apply
            checkUserThenApply(taikhoan, matkhau, email);
        });

        imgclose.setOnClickListener(v -> dismiss());

        builder.setView(view);
        return builder.create();
    }

    private void checkUserThenApply(String user, String pass, String email) {
        Dataservice dataservice = APIService.getService();
        Call<ResponseModel> call = dataservice.checkusername(user);
        call.enqueue(new Callback<ResponseModel>() {
            @Override public void onResponse(Call<ResponseModel> c, Response<ResponseModel> r) {
                if (r.isSuccessful() && r.body() != null && "1".equals(r.body().getSuccess())) {
                    toast("Tài khoản đã được sử dụng");
                } else {
                    // Không cần OTP: trả thẳng dữ liệu về Activity để gọi register()
                    listener.apply(user, pass, email);
                    dismiss();
                }
            }
            @Override public void onFailure(Call<ResponseModel> c, Throwable t) {
                // Nếu server check lỗi, vẫn cho đăng ký để server xử lý tiếp
                listener.apply(user, pass, email);
                dismiss();
            }
        });
    }

    private static String getText(TextInputLayout til) {
        return til.getEditText() != null ? til.getEditText().getText().toString().trim() : "";
    }
    private void toast(String m) { Toast.makeText(getActivity(), m, Toast.LENGTH_SHORT).show(); }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        listener = (ExampleDialogListener) context;
    }
    public interface ExampleDialogListener{
        void apply(String taikhoan, String matkhau, String email);
    }
}
