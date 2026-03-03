package com.lerka.bookworm;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class BookAdapter extends RecyclerView.Adapter<BookAdapter.ViewHolder> {

    private List<Book> bookList;
    private Context context;
    private AppDatabase database;

    public BookAdapter(List<Book> bookList, Context context, AppDatabase database) {
        this.bookList = bookList;
        this.context = context;
        this.database = database;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_book, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Book book = bookList.get(position);

        holder.tvTitle.setText(book.getTitle());
        holder.tvAuthor.setText("Автор: " + (book.getAuthor() != null ? book.getAuthor() : "Неизвестен"));
        holder.tvGenre.setText("#" + (book.getGenre() != null ? book.getGenre() : "не указан"));
        holder.tvRating.setText("★ " + book.getRating());
        holder.cbFavorite.setChecked(book.isFavorite());

        // Обработка избранного
        holder.cbFavorite.setOnCheckedChangeListener(null); // Убираем предыдущий listener
        holder.cbFavorite.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                book.setFavorite(isChecked);
                new Thread(() -> {
                    database.bookDao().update(book);
                }).start();

                Toast.makeText(context,
                        isChecked ? "Книга добавлена в избранное" : "Книга удалена из избранного",
                        Toast.LENGTH_SHORT).show();
            }
        });

        holder.btnDetails.setOnClickListener(v -> {
            // Показываем детали книги
            BookDetailsDialogFragment dialog = BookDetailsDialogFragment.newInstance(
                    book.getTitle(),
                    book.getAuthor(),
                    book.getDescription(),
                    book.getComment(),
                    book.getRating()
            );

            if (context instanceof androidx.fragment.app.FragmentActivity) {
                dialog.show(((androidx.fragment.app.FragmentActivity) context).getSupportFragmentManager(),
                        "book_details");
            }
        });
    }

    @Override
    public int getItemCount() {
        return bookList.size();
    }

    public void updateBooks(List<Book> newBooks) {
        bookList.clear();
        bookList.addAll(newBooks);
        notifyDataSetChanged();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvAuthor, tvGenre, tvRating;
        CheckBox cbFavorite;
        Button btnDetails;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvAuthor = itemView.findViewById(R.id.tvAuthor);
            tvGenre = itemView.findViewById(R.id.tvGenre);
            tvRating = itemView.findViewById(R.id.tvRating);
            cbFavorite = itemView.findViewById(R.id.cbFavorite);
            btnDetails = itemView.findViewById(R.id.btnDetails);
        }
    }
}