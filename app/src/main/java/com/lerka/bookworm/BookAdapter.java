package com.lerka.bookworm;

import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.CheckBox;
import android.content.Context;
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

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        // ИСПРАВЛЕННЫЙ ID ЛАЙАУТА
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_book, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        Book book = bookList.get(position);

        holder.tvTitle.setText(book.getTitle());
        holder.tvAuthor.setText("Автор: " + book.getAuthor());
        holder.tvGenre.setText("#" + (book.getGenre() != null ? book.getGenre() : "не указан"));
        holder.tvRating.setText("★ " + book.getRating());
        holder.cbFavorite.setChecked(book.isFavorite());

        // Ограничение на количество избранных книг
        int favoriteCount = database.bookDao().getFavoriteCount(book.getUserId());
        holder.cbFavorite.setEnabled(book.isFavorite() || favoriteCount < 5);

        holder.cbFavorite.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked && !book.isFavorite()) {
                if (favoriteCount >= 5) {
                    Toast.makeText(context, "Максимум 5 избранных книг", Toast.LENGTH_SHORT).show();
                    holder.cbFavorite.setChecked(false);
                    return;
                }
            }
            book.setFavorite(isChecked);
            database.bookDao().update(book);
        });

        holder.btnDetails.setOnClickListener(v -> {
            // Пока временно просто показываем Toast
            Toast.makeText(context,
                    "Детали книги: " + book.getTitle(),
                    Toast.LENGTH_SHORT).show();

            // Позже можно раскомментировать:
            /*
            BookDetailsDialogFragment dialog = BookDetailsDialogFragment.newInstance(
                book.getTitle(), book.getAuthor(), book.getDescription(), book.getComment());
            dialog.show(((androidx.fragment.app.FragmentActivity) context).getSupportFragmentManager(),
                "book_details");
            */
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

        public ViewHolder(View itemView) {
            super(itemView);
            // ИСПРАВЛЕННЫЕ ID ВЬЮ
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvAuthor = itemView.findViewById(R.id.tvAuthor);
            tvGenre = itemView.findViewById(R.id.tvGenre);
            tvRating = itemView.findViewById(R.id.tvRating);
            cbFavorite = itemView.findViewById(R.id.cbFavorite);
            btnDetails = itemView.findViewById(R.id.btnDetails);
        }
    }
}