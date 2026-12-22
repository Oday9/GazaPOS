package oday.alqarra.gazapos_odayalqarra.ui;

import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import oday.alqarra.gazapos_odayalqarra.MainActivity;
import oday.alqarra.gazapos_odayalqarra.R;

public final class HomeFragment extends Fragment {
    @Nullable
    @Override
    public View onCreateView(@NonNull android.view.LayoutInflater inflater,
                             @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        LinearLayout layout = Ui.column(requireContext());
        layout.setBackgroundColor(requireContext().getColor(R.color.color_background));
        layout.addView(Ui.text(requireContext(), getString(R.string.phase3_placeholder),
                R.dimen.text_body));
        return layout;
    }

    @Override
    public void onResume() {
        super.onResume();
        ((MainActivity) requireActivity()).setToolbarTitle(R.string.screen_dashboard);
    }
}
