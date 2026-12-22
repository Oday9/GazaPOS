package oday.alqarra.gazapos_odayalqarra.ui;

import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.util.ArrayList;
import java.util.List;

import oday.alqarra.gazapos_odayalqarra.MainActivity;
import oday.alqarra.gazapos_odayalqarra.R;
import oday.alqarra.gazapos_odayalqarra.data.PosRepository;
import oday.alqarra.gazapos_odayalqarra.data.model.Entities.Category;
import oday.alqarra.gazapos_odayalqarra.data.model.Entities.Product;

public final class ProductFormFragment extends Fragment {
    private static final String ARG_PRODUCT_ID = "product_id";

    public static ProductFormFragment newInstance(long productId) {
        ProductFormFragment fragment = new ProductFormFragment();
        Bundle arguments = new Bundle();
        arguments.putLong(ARG_PRODUCT_ID, productId);
        fragment.setArguments(arguments);
        return fragment;
    }

    private final List<Category> categories = new ArrayList<>();
    private PosRepository repository;
    private android.widget.EditText nameField;
    private android.widget.EditText codeField;
    private android.widget.EditText buyPriceField;
    private android.widget.EditText sellPriceField;
    private android.widget.EditText quantityField;
    private android.widget.EditText minStockField;
    private Spinner categorySpinner;
    private Spinner unitSpinner;
    private Product existingProduct;
    private boolean existingProductLoaded;

    @Nullable
    @Override
    public View onCreateView(@NonNull android.view.LayoutInflater inflater,
                             @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        repository = ((MainActivity) requireActivity()).getRepository();
        long productId = requireArguments().getLong(ARG_PRODUCT_ID, -1);
        ScrollView scrollView = new ScrollView(requireContext());
        LinearLayout form = Ui.column(requireContext());

        nameField = Ui.textEdit(requireContext(), R.string.product_name);
        codeField = Ui.textEdit(requireContext(), R.string.product_code);
        categorySpinner = new Spinner(requireContext());
        buyPriceField = Ui.decimalEdit(requireContext(), R.string.buy_price);
        sellPriceField = Ui.decimalEdit(requireContext(), R.string.sell_price);
        quantityField = Ui.decimalEdit(requireContext(), R.string.initial_quantity);
        minStockField = Ui.decimalEdit(requireContext(), R.string.min_stock);
        unitSpinner = new Spinner(requireContext());

        form.addView(nameField);
        form.addView(codeField);
        form.addView(categorySpinner);
        form.addView(buyPriceField);
        form.addView(sellPriceField);
        if (productId < 0) {
            form.addView(quantityField);
        } else {
            quantityField.setVisibility(View.GONE);
        }
        form.addView(unitSpinner);
        form.addView(minStockField);
        TextView stockHint = Ui.text(requireContext(), getString(R.string.stock_adjustment_hint),
                R.dimen.text_small);
        stockHint.setTextColor(requireContext().getColor(R.color.color_muted));
        form.addView(stockHint);
        form.addView(Ui.button(requireContext(), R.string.save));
        View saveButton = form.getChildAt(form.getChildCount() - 1);
        saveButton.setOnClickListener(view -> saveProduct(productId));

        ArrayAdapter<String> unitAdapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item,
                getResources().getStringArray(R.array.product_units));
        unitAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        unitSpinner.setAdapter(unitAdapter);
        minStockField.setText("0");
        quantityField.setText("0");

        scrollView.addView(form);
        repository.getCategories().observe(getViewLifecycleOwner(), this::setCategories);
        if (productId >= 0) {
            repository.getProducts().observe(getViewLifecycleOwner(), rows -> {
                if (!existingProductLoaded && rows != null) {
                    for (Product product : rows) {
                        if (product.id == productId) {
                            existingProduct = product;
                            populateFields(product);
                            existingProductLoaded = true;
                            break;
                        }
                    }
                }
            });
        }
        return scrollView;
    }

    private void setCategories(List<Category> rows) {
        categories.clear();
        if (rows != null) {
            categories.addAll(rows);
        }
        List<String> labels = new ArrayList<>();
        for (Category category : categories) {
            labels.add(category.name);
        }
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, labels);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        categorySpinner.setAdapter(adapter);
        if (existingProduct != null) {
            selectCategory(existingProduct.categoryId);
        }
    }

    private void populateFields(Product product) {
        nameField.setText(product.name);
        codeField.setText(product.code);
        buyPriceField.setText(String.valueOf(product.buyPrice));
        sellPriceField.setText(String.valueOf(product.sellPrice));
        minStockField.setText(String.valueOf(product.minStock));
        int unitPosition = "KG".equals(product.unit) ? 1 : "BOX".equals(product.unit) ? 2 : 0;
        unitSpinner.setSelection(unitPosition);
        selectCategory(product.categoryId);
    }

    private void selectCategory(long categoryId) {
        for (int index = 0; index < categories.size(); index++) {
            if (categories.get(index).id == categoryId) {
                categorySpinner.setSelection(index);
                return;
            }
        }
    }

    private void saveProduct(long productId) {
        if (nameField.getText().toString().trim().isEmpty()
                || codeField.getText().toString().trim().isEmpty()) {
            showError(R.string.error_required);
            return;
        }
        if (categories.isEmpty()) {
            showError(R.string.error_no_categories);
            return;
        }
        if (productId >= 0 && existingProduct == null) {
            showError(R.string.error_product_not_ready);
            return;
        }

        Double buyPrice = parseNonNegative(buyPriceField.getText().toString());
        Double sellPrice = parseNonNegative(sellPriceField.getText().toString());
        Double minStock = parseNonNegative(minStockField.getText().toString());
        Double quantity = productId < 0
                ? parseNonNegative(quantityField.getText().toString())
                : existingProduct == null ? null : existingProduct.quantity;
        if (buyPrice == null || sellPrice == null || minStock == null || quantity == null) {
            showError(R.string.error_number);
            return;
        }

        int categoryPosition = categorySpinner.getSelectedItemPosition();
        if (categoryPosition < 0 || categoryPosition >= categories.size()) {
            showError(R.string.error_no_categories);
            return;
        }
        Category selectedCategory = categories.get(categoryPosition);
        String[] unitValues = {"PIECE", "KG", "BOX"};
        int unitPosition = unitSpinner.getSelectedItemPosition();
        if (unitPosition < 0 || unitPosition >= unitValues.length) {
            showError(R.string.error_required);
            return;
        }
        String unit = unitValues[unitPosition];
        Product product = new Product(productId < 0 ? 0 : productId,
                nameField.getText().toString().trim(), codeField.getText().toString().trim(),
                selectedCategory.id, buyPrice, sellPrice, quantity, unit, minStock,
                existingProduct == null || existingProduct.isActive);
        PosRepository.WriteCallback callback = new PosRepository.WriteCallback() {
            @Override
            public void onSuccess(long rowId) {
                if (isAdded()) {
                    Ui.toast(requireContext(), R.string.saved);
                    ((MainActivity) requireActivity()).navigateToProducts();
                }
            }

            @Override
            public void onError(String message) {
                if (isAdded()) {
                    showError(R.string.error_database);
                }
            }
        };
        if (productId < 0) {
            repository.insertProduct(product, callback);
        } else {
            repository.updateProduct(product, callback);
        }
    }

    private Double parseNonNegative(String value) {
        try {
            double parsed = Double.parseDouble(value.trim());
            return Double.isFinite(parsed) && parsed >= 0 ? parsed : null;
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    private void showError(int messageResource) {
        Ui.toast(requireContext(), messageResource);
    }

    @Override
    public void onResume() {
        super.onResume();
        ((MainActivity) requireActivity()).setToolbarTitle(
                requireArguments().getLong(ARG_PRODUCT_ID, -1) < 0
                        ? R.string.screen_add_product : R.string.screen_edit_product);
    }
}
