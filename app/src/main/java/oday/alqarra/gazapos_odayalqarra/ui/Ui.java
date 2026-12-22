package oday.alqarra.gazapos_odayalqarra.ui;

import android.content.Context;
import android.content.res.Resources;
import android.text.InputType;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import oday.alqarra.gazapos_odayalqarra.R;

public final class Ui {
    private Ui() {
    }

    public static LinearLayout column(Context context) {
        LinearLayout layout = new LinearLayout(context);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        int padding = dimension(context, R.dimen.space_medium);
        layout.setPadding(padding, padding, padding, padding);
        return layout;
    }

    public static TextView text(Context context, CharSequence value, int sizeResource) {
        TextView textView = new TextView(context);
        textView.setText(value);
        textView.setTextColor(context.getColor(R.color.color_text));
        textView.setTextSize(TypedValue.COMPLEX_UNIT_PX,
                context.getResources().getDimension(sizeResource));
        textView.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        return textView;
    }

    public static EditText edit(Context context, int hintResource, int inputType) {
        EditText editText = new EditText(context);
        editText.setHint(hintResource);
        editText.setInputType(inputType);
        editText.setSingleLine(true);
        editText.setTextSize(TypedValue.COMPLEX_UNIT_PX,
                context.getResources().getDimension(R.dimen.text_body));
        editText.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        editText.setMinimumHeight(dimension(context, R.dimen.minimum_touch_target));
        return editText;
    }

    public static EditText textEdit(Context context, int hintResource) {
        return edit(context, hintResource, InputType.TYPE_CLASS_TEXT
                | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
    }

    public static EditText decimalEdit(Context context, int hintResource) {
        return edit(context, hintResource,
                InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL
                        | InputType.TYPE_NUMBER_FLAG_SIGNED);
    }

    public static MaterialButton button(Context context, int textResource) {
        MaterialButton button = new MaterialButton(context);
        button.setText(textResource);
        button.setMinimumHeight(dimension(context, R.dimen.minimum_touch_target));
        return button;
    }

    public static RecyclerView recyclerView(Context context) {
        RecyclerView recyclerView = new RecyclerView(context);
        recyclerView.setLayoutManager(new LinearLayoutManager(context));
        recyclerView.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        recyclerView.setClipToPadding(false);
        recyclerView.setPadding(0, 0, 0, dimension(context, R.dimen.space_small));
        return recyclerView;
    }

    public static View space(Context context, int dimensionResource) {
        View view = new View(context);
        view.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dimension(context, dimensionResource)));
        return view;
    }

    public static void toast(Context context, int messageResource) {
        Toast.makeText(context, messageResource, Toast.LENGTH_SHORT).show();
    }

    public static int dimension(Context context, int resourceId) {
        return context.getResources().getDimensionPixelSize(resourceId);
    }

    public static void setVisible(View view, boolean visible) {
        view.setVisibility(visible ? View.VISIBLE : View.GONE);
    }
}
