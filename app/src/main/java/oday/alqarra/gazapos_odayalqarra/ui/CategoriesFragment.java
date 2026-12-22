package oday.alqarra.gazapos_odayalqarra.ui;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import oday.alqarra.gazapos_odayalqarra.MainActivity;
import oday.alqarra.gazapos_odayalqarra.R;
import oday.alqarra.gazapos_odayalqarra.data.PosRepository;
import oday.alqarra.gazapos_odayalqarra.data.model.Entities.Category;

public final class CategoriesFragment extends Fragment {
    private PosTextAdapter adapter;
    private android.widget.TextView emptyView;
    private PosRepository repository;

    @Nullable
    @Override
    public View onCreateView(@NonNull android.view.LayoutInflater inflater,
                             @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        repository = ((MainActivity) requireActivity()).getRepository();
        LinearLayout root = Ui.column(requireContext());
        root.addView(Ui.button(requireContext(), R.string.add));
        root.getChildAt(0).setOnClickListener(view -> showCategoryDialog(null));
        emptyView = Ui.text(requireContext(), getString(R.string.empty_categories),
                R.dimen.text_body);
        emptyView.setGravity(android.view.Gravity.CENTER);
        root.addView(emptyView, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));

        RecyclerView recyclerView = Ui.recyclerView(requireContext());
        adapter = new PosTextAdapter(requireContext(), new PosTextAdapter.OnRowClickListener() {
            @Override
            public void onRowClick(PosTextAdapter.Row row) {
                Category selected = findCategory(row.id);
                if (selected != null) {
                    showCategoryDialog(selected);
                }
            }

            @Override
            public boolean onRowLongClick(PosTextAdapter.Row row) {
                confirmDelete(row.id, row.title);
                return true;
            }
        });
        recyclerView.setAdapter(adapter);
        root.addView(recyclerView, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));

        repository.getCategories().observe(getViewLifecycleOwner(), this::showCategories);
        return root;
    }

    private List<Category> currentCategories = new ArrayList<>();

    private void showCategories(List<Category> categories) {
        currentCategories.clear();
        if (categories != null) {
            currentCategories.addAll(categories);
        }
        List<PosTextAdapter.Row> rows = new ArrayList<>();
        for (Category category : currentCategories) {
            rows.add(new PosTextAdapter.Row(category.id, category.name,
                    getString(R.string.category_row_hint), ""));
        }
        adapter.submitRows(rows);
        Ui.setVisible(emptyView, rows.isEmpty());
    }

    private Category findCategory(long id) {
        for (Category category : currentCategories) {
            if (category.id == id) {
                return category;
            }
        }
        return null;
    }

    private void showCategoryDialog(Category category) {
        EditText nameField = Ui.textEdit(requireContext(), R.string.category_add);
        if (category != null) {
            nameField.setText(category.name);
        }
        new AlertDialog.Builder(requireContext())
                .setTitle(category == null ? R.string.category_add : R.string.category_rename)
                .setView(nameField)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.save, (dialog, which) -> {
                    String name = nameField.getText().toString().trim();
                    if (name.isEmpty()) {
                        Ui.toast(requireContext(), R.string.error_required);
                        return;
                    }
                    PosRepository.WriteCallback callback = new PosRepository.WriteCallback() {
                        @Override
                        public void onSuccess(long rowId) {
                            if (isAdded()) {
                                Ui.toast(requireContext(), R.string.saved);
                            }
                        }

                        @Override
                        public void onError(String message) {
                            if (isAdded()) {
                                Ui.toast(requireContext(), R.string.error_database);
                            }
                        }
                    };
                    if (category == null) {
                        repository.insertCategory(name, callback);
                    } else {
                        repository.updateCategory(new Category(category.id, name), callback);
                    }
                })
                .show();
    }

    private void confirmDelete(long categoryId, String name) {
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.category_delete_title)
                .setMessage(getString(R.string.category_delete_message, name))
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.delete, (dialog, which) ->
                        repository.deleteCategory(categoryId, new PosRepository.WriteCallback() {
                            @Override
                            public void onSuccess(long rowId) {
                                if (isAdded()) {
                                    Ui.toast(requireContext(), R.string.deleted);
                                }
                            }

                            @Override
                            public void onError(String message) {
                                if (isAdded()) {
                                    Ui.toast(requireContext(), R.string.error_category_in_use);
                                }
                            }
                        }))
                .show();
    }

    @Override
    public void onResume() {
        super.onResume();
        ((MainActivity) requireActivity()).setToolbarTitle(R.string.screen_categories);
    }
}
