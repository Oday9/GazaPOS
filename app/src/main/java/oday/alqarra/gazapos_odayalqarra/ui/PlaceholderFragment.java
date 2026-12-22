package oday.alqarra.gazapos_odayalqarra.ui;

import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public final class PlaceholderFragment extends Fragment {
    private static final String ARG_MESSAGE = "message";
    private static final String ARG_TITLE = "title";
    private static final String ARG_ACTION_LABEL = "action_label";
    private static final String ARG_ACTION_TITLE = "action_title";

    public static PlaceholderFragment newInstance(int messageResource) {
        return newInstance(messageResource, 0, 0, 0);
    }

    public static PlaceholderFragment newInstance(int messageResource, int titleResource,
                                                  int actionLabelResource, int actionTitleResource) {
        PlaceholderFragment fragment = new PlaceholderFragment();
        Bundle arguments = new Bundle();
        arguments.putInt(ARG_MESSAGE, messageResource);
        arguments.putInt(ARG_TITLE, titleResource);
        arguments.putInt(ARG_ACTION_LABEL, actionLabelResource);
        arguments.putInt(ARG_ACTION_TITLE, actionTitleResource);
        fragment.setArguments(arguments);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull android.view.LayoutInflater inflater,
                             @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        LinearLayout layout = Ui.column(requireContext());
        layout.setGravity(android.view.Gravity.CENTER);
        int messageResource = requireArguments().getInt(ARG_MESSAGE);
        layout.addView(Ui.text(requireContext(), getString(messageResource),
                oday.alqarra.gazapos_odayalqarra.R.dimen.text_body));
        int actionLabel = requireArguments().getInt(ARG_ACTION_LABEL);
        if (actionLabel != 0) {
            layout.addView(Ui.space(requireContext(), oday.alqarra.gazapos_odayalqarra.R.dimen.space_medium));
            layout.addView(Ui.button(requireContext(), actionLabel));
            int actionTitle = requireArguments().getInt(ARG_ACTION_TITLE);
            layout.getChildAt(layout.getChildCount() - 1).setOnClickListener(view ->
                    ((oday.alqarra.gazapos_odayalqarra.MainActivity) requireActivity()).showChild(
                            newInstance(messageResource, actionTitle, 0, 0), actionTitle));
        }
        return layout;
    }

    @Override
    public void onResume() {
        super.onResume();
        int title = requireArguments().getInt(ARG_TITLE);
        if (title != 0) {
            ((oday.alqarra.gazapos_odayalqarra.MainActivity) requireActivity())
                    .setToolbarTitle(title);
        }
    }
}
