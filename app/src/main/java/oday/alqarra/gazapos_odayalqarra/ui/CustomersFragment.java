package oday.alqarra.gazapos_odayalqarra.ui;

import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

import oday.alqarra.gazapos_odayalqarra.MainActivity;
import oday.alqarra.gazapos_odayalqarra.R;

public final class CustomersFragment extends Fragment {
    @Nullable
    @Override
    public View onCreateView(@NonNull android.view.LayoutInflater inflater,
                             @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        LinearLayout root = Ui.column(requireContext());
        root.addView(Ui.button(requireContext(), R.string.add));
        root.getChildAt(0).setOnClickListener(view ->
                ((MainActivity) requireActivity()).openNewCustomerForm());

        TabLayout tabs = new TabLayout(requireContext());
        ViewPager2 pager = new ViewPager2(requireContext());
        pager.setAdapter(new CustomerPages(this));
        new TabLayoutMediator(tabs, pager, (tab, position) ->
                tab.setText(getString(position == 0
                        ? R.string.customers_all : R.string.customers_debtors))).attach();
        root.addView(tabs);
        root.addView(pager, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        return root;
    }

    @Override
    public void onResume() {
        super.onResume();
        ((MainActivity) requireActivity()).setToolbarTitle(R.string.screen_customers);
    }

    private static final class CustomerPages extends androidx.viewpager2.adapter.FragmentStateAdapter {
        CustomerPages(@NonNull Fragment fragment) {
            super(fragment);
        }

        @NonNull
        @Override
        public Fragment createFragment(int position) {
            return CustomerListFragment.newInstance(position == 1);
        }

        @Override
        public int getItemCount() {
            return 2;
        }
    }
}
