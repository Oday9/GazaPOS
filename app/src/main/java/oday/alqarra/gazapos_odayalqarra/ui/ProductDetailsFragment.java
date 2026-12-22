package oday.alqarra.gazapos_odayalqarra.ui;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import oday.alqarra.gazapos_odayalqarra.MainActivity;
import oday.alqarra.gazapos_odayalqarra.R;
import oday.alqarra.gazapos_odayalqarra.data.PosRepository;
import oday.alqarra.gazapos_odayalqarra.data.model.Entities.Category;
import oday.alqarra.gazapos_odayalqarra.data.model.Entities.Product;
import oday.alqarra.gazapos_odayalqarra.data.model.Entities.StockMovement;

public final class ProductDetailsFragment extends Fragment {
    private static final String ARG_PRODUCT_ID = "product_id";

    public static ProductDetailsFragment newInstance(long productId) {
        ProductDetailsFragment fragment = new ProductDetailsFragment();
        Bundle arguments = new Bundle();
        arguments.putLong(ARG_PRODUCT_ID, productId);
        fragment.setArguments(arguments);
        return fragment;
    }

    private final List<Category> categories = new ArrayList<>();
    private Product product;
    private android.widget.TextView details;
    private android.widget.TextView emptyView;
    private PosTextAdapter movementAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull android.view.LayoutInflater inflater,
                             @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        long productId = requireArguments().getLong(ARG_PRODUCT_ID);
        PosRepository repository = ((MainActivity) requireActivity()).getRepository();
        ScrollView scroll = new ScrollView(requireContext());
        LinearLayout root = Ui.column(requireContext());
        details = Ui.text(requireContext(), "", R.dimen.text_body);
        root.addView(details);

        LinearLayout actions = new LinearLayout(requireContext());
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.addView(Ui.button(requireContext(), R.string.restock),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        actions.addView(Ui.button(requireContext(), R.string.adjust_stock),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        root.addView(actions);
        actions.getChildAt(0).setOnClickListener(view -> showRestockDialog(repository, productId));
        actions.getChildAt(1).setOnClickListener(view -> showAdjustmentDialog(repository, productId));

        root.addView(Ui.button(requireContext(), R.string.edit));
        root.getChildAt(root.getChildCount() - 1).setOnClickListener(view ->
                ((MainActivity) requireActivity()).openProductForm(productId));
        root.addView(Ui.button(requireContext(), R.string.deactivate));
        root.getChildAt(root.getChildCount() - 1).setOnClickListener(view ->
                confirmDeactivation(repository, productId));

        root.addView(Ui.text(requireContext(), getString(R.string.stock_history),
                R.dimen.text_title));
        emptyView = Ui.text(requireContext(), getString(R.string.empty_movements),
                R.dimen.text_small);
        root.addView(emptyView);
        RecyclerView movements = Ui.recyclerView(requireContext());
        movementAdapter = new PosTextAdapter(requireContext(),
                new PosTextAdapter.OnRowClickListener() {
                    @Override
                    public void onRowClick(PosTextAdapter.Row row) {
                    }

                    @Override
                    public boolean onRowLongClick(PosTextAdapter.Row row) {
                        return false;
                    }
                });
        movements.setAdapter(movementAdapter);
        root.addView(movements, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                Ui.dimension(requireContext(), R.dimen.product_history_height)));
        scroll.addView(root);

        repository.getProducts().observe(getViewLifecycleOwner(), rows -> {
            product = findProduct(rows, productId);
            renderDetails();
        });
        repository.getCategories().observe(getViewLifecycleOwner(), rows -> {
            categories.clear();
            if (rows != null) {
                categories.addAll(rows);
            }
            renderDetails();
        });
        repository.getStockMovements().observe(getViewLifecycleOwner(), rows ->
                renderMovements(rows, productId));
        return scroll;
    }

    private Product findProduct(List<Product> rows, long id) {
        if (rows != null) {
            for (Product row : rows) {
                if (row.id == id) {
                    return row;
                }
            }
        }
        return null;
    }

    private void renderDetails() {
        if (product == null) {
            details.setText(R.string.empty_products);
            return;
        }
        String categoryName = getString(R.string.unknown_category);
        for (Category category : categories) {
            if (category.id == product.categoryId) {
                categoryName = category.name;
                break;
            }
        }
        String unit = getResources().getStringArray(R.array.product_units)[
                "KG".equals(product.unit) ? 1 : "BOX".equals(product.unit) ? 2 : 0];
        details.setText(getString(R.string.product_details_summary, product.name, product.code,
                categoryName, product.buyPrice, product.sellPrice,
                product.sellPrice - product.buyPrice, product.quantity, unit, product.minStock));
    }

    private void renderMovements(List<StockMovement> movements, long productId) {
        List<PosTextAdapter.Row> rows = new ArrayList<>();
        if (movements != null) {
            for (StockMovement movement : movements) {
                if (movement.productId != productId) {
                    continue;
                }
                rows.add(new PosTextAdapter.Row(movement.id, reasonName(movement.reason),
                        getString(R.string.stock_history_row,
                                movement.quantityChange,
                                DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT)
                                        .format(new Date(movement.dateTime)),
                                movement.note == null ? "" : movement.note), ""));
            }
        }
        movementAdapter.submitRows(rows);
        Ui.setVisible(emptyView, rows.isEmpty());
    }

    private String reasonName(String reason) {
        switch (reason) {
            case "RESTOCK":
                return getString(R.string.stock_reason_restock);
            case "ADJUST":
                return getString(R.string.stock_reason_adjust);
            case "SALE":
                return getString(R.string.stock_reason_sale);
            case "RETURN":
                return getString(R.string.stock_reason_return);
            default:
                return reason;
        }
    }

    private void showRestockDialog(PosRepository repository, long productId) {
        LinearLayout form = Ui.column(requireContext());
        EditText amount = Ui.decimalEdit(requireContext(), R.string.restock_quantity);
        EditText price = Ui.decimalEdit(requireContext(), R.string.buy_price);
        form.addView(amount);
        form.addView(price);
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.restock)
                .setView(form)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.save, (dialog, which) -> {
                    Double quantity = parseNumber(amount);
                    Double buyPrice = parseNumber(price);
                    if (quantity == null || quantity <= 0 || buyPrice == null || buyPrice < 0) {
                        Ui.toast(requireContext(), R.string.error_number);
                        return;
                    }
                    repository.restockProduct(productId, quantity, buyPrice,
                            stockCallback());
                })
                .show();
    }

    private void showAdjustmentDialog(PosRepository repository, long productId) {
        LinearLayout form = Ui.column(requireContext());
        EditText quantity = Ui.decimalEdit(requireContext(), R.string.adjust_quantity);
        EditText reason = Ui.textEdit(requireContext(), R.string.adjust_reason);
        form.addView(quantity);
        form.addView(reason);
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.adjust_stock)
                .setView(form)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.save, (dialog, which) -> {
                    Double newQuantity = parseNumber(quantity);
                    String note = reason.getText().toString().trim();
                    if (newQuantity == null || newQuantity < 0) {
                        Ui.toast(requireContext(), R.string.error_number);
                    } else if (note.isEmpty()) {
                        Ui.toast(requireContext(), R.string.error_required);
                    } else {
                        repository.adjustProductStock(productId, newQuantity, note,
                                stockCallback());
                    }
                })
                .show();
    }

    private Double parseNumber(EditText field) {
        try {
            double value = Double.parseDouble(field.getText().toString().trim());
            return Double.isFinite(value) ? value : null;
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    private PosRepository.WriteCallback stockCallback() {
        return new PosRepository.WriteCallback() {
            @Override
            public void onSuccess(long rowId) {
                if (isAdded()) {
                    Ui.toast(requireContext(), R.string.stock_updated);
                }
            }

            @Override
            public void onError(String message) {
                if (isAdded()) {
                    Ui.toast(requireContext(), R.string.error_database);
                }
            }
        };
    }

    private void confirmDeactivation(PosRepository repository, long productId) {
        if (product == null) {
            return;
        }
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.deactivate)
                .setMessage(R.string.product_deactivate_confirm)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.confirm, (dialog, which) -> {
                    Product inactive = new Product(product.id, product.name, product.code,
                            product.categoryId, product.buyPrice, product.sellPrice,
                            product.quantity, product.unit, product.minStock, false);
                    repository.updateProduct(inactive, new PosRepository.WriteCallback() {
                        @Override
                        public void onSuccess(long rowId) {
                            if (isAdded()) {
                                ((MainActivity) requireActivity()).navigateToProducts();
                            }
                        }

                        @Override
                        public void onError(String message) {
                            if (isAdded()) {
                                Ui.toast(requireContext(), R.string.error_database);
                            }
                        }
                    });
                })
                .show();
    }

    @Override
    public void onResume() {
        super.onResume();
        ((MainActivity) requireActivity()).setToolbarTitle(R.string.screen_product_details);
    }
}
