package com.lerka.bookworm;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import java.util.ArrayList;

public class WishlistFragment extends Fragment {

    private ListView listViewWishlist;
    private EditText etNewBook;
    private Button btnAddToWishlist;
    private ArrayList<String> wishlist;
    private ArrayAdapter<String> adapter;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_wishlist, container, false);

        initViews(view);
        loadWishlist();

        return view;
    }

    private void initViews(View view) {
        listViewWishlist = view.findViewById(R.id.listViewWishlist);
        etNewBook = view.findViewById(R.id.etNewBook);
        btnAddToWishlist = view.findViewById(R.id.btnAddToWishlist);

        wishlist = new ArrayList<>();
        adapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_list_item_1, wishlist);
        listViewWishlist.setAdapter(adapter);

        btnAddToWishlist.setOnClickListener(v -> addToWishlist());

        // Долгое нажатие для удаления
        listViewWishlist.setOnItemLongClickListener((parent, view1, position, id) -> {
            removeFromWishlist(position);
            return true;
        });
    }

    private void addToWishlist() {
        String bookTitle = etNewBook.getText().toString().trim();

        if (bookTitle.isEmpty()) {
            Toast.makeText(getContext(), "Введите название книги", Toast.LENGTH_SHORT).show();
            return;
        }

        wishlist.add(bookTitle);
        adapter.notifyDataSetChanged();
        etNewBook.setText("");
        saveWishlist();

        Toast.makeText(getContext(), "Книга добавлена в список желаний", Toast.LENGTH_SHORT).show();
    }

    private void removeFromWishlist(int position) {
        if (position >= 0 && position < wishlist.size()) {
            String removedBook = wishlist.remove(position);
            adapter.notifyDataSetChanged();
            saveWishlist();

            Toast.makeText(getContext(),
                    "Книга \"" + removedBook + "\" удалена",
                    Toast.LENGTH_SHORT).show();
        }
    }

    private void loadWishlist() {
        // Загрузка из SharedPreferences
        String savedWishlist = requireActivity()
                .getSharedPreferences("BookwormPrefs", 0)
                .getString("wishlist", "");

        if (!savedWishlist.isEmpty()) {
            String[] books = savedWishlist.split(";;");
            for (String book : books) {
                if (!book.isEmpty()) {
                    wishlist.add(book);
                }
            }
            adapter.notifyDataSetChanged();
        }
    }

    private void saveWishlist() {
        StringBuilder sb = new StringBuilder();
        for (String book : wishlist) {
            sb.append(book).append(";;");
        }

        requireActivity()
                .getSharedPreferences("BookwormPrefs", 0)
                .edit()
                .putString("wishlist", sb.toString())
                .apply();
    }
}