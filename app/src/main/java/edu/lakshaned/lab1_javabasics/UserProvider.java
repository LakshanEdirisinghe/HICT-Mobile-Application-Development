package edu.lakshaned.lab1_javabasics;

import android.content.ContentProvider;
import android.content.ContentUris;
import android.content.ContentValues;
import android.content.UriMatcher;
import android.database.Cursor;
import android.net.Uri;

public class UserProvider extends ContentProvider {

    // Content Provider Authority
    public static final String AUTHORITY =
            "com.example.uidesignlab.provider";

    // Content URI
    public static final Uri CONTENT_URI =
            Uri.parse("content://" + AUTHORITY + "/users");

    // URI Match Codes
    private static final int USERS = 1;
    private static final int USER_ID = 2;

    // URI Matcher
    private static final UriMatcher URI_MATCHER =
            new UriMatcher(UriMatcher.NO_MATCH);

    static {
        URI_MATCHER.addURI(AUTHORITY, "users", USERS);
        URI_MATCHER.addURI(AUTHORITY, "users/#", USER_ID);
    }

    private UserDao userDao;

    @Override
    public boolean onCreate() {

        userDao = AppDatabase
                .getInstance(getContext())
                .userDao();

        return true;
    }

    // READ DATA
    @Override
    public Cursor query(Uri uri, String[] projection,
                        String selection, String[] selectionArgs,
                        String sortOrder) {

        Cursor cursor;

        switch (URI_MATCHER.match(uri)) {

            case USERS:
                cursor = userDao.getAllCursor();
                break;

            case USER_ID:
                long id = ContentUris.parseId(uri);
                cursor = userDao.getByIdCursor(id);
                break;

            default:
                throw new IllegalArgumentException("Unknown URI: " + uri);
        }

        cursor.setNotificationUri(
                getContext().getContentResolver(), uri
        );

        return cursor;
    }

    // GET DATA TYPE
    @Override
    public String getType(Uri uri) {

        switch (URI_MATCHER.match(uri)) {

            case USERS:
                return "vnd.android.cursor.dir/vnd."
                        + AUTHORITY + ".users";

            case USER_ID:
                return "vnd.android.cursor.item/vnd."
                        + AUTHORITY + ".users";

            default:
                throw new IllegalArgumentException("Unknown URI: " + uri);
        }
    }

    // INSERT DATA
    @Override
    public Uri insert(Uri uri, ContentValues values) {

        if (URI_MATCHER.match(uri) != USERS) {
            throw new IllegalArgumentException(
                    "Invalid URI for insert: " + uri
            );
        }

        if (values == null) {
            throw new IllegalArgumentException(
                    "ContentValues cannot be null"
            );
        }

        String name = values.getAsString("name");

        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "User name cannot be empty"
            );
        }

        long id = userDao.insert(new UserRecord(name.trim()));

        getContext().getContentResolver()
                .notifyChange(CONTENT_URI, null);

        return ContentUris.withAppendedId(CONTENT_URI, id);
    }

    // UPDATE DATA
    @Override
    public int update(Uri uri, ContentValues values,
                      String selection, String[] selectionArgs) {

        if (URI_MATCHER.match(uri) != USER_ID) {
            throw new IllegalArgumentException(
                    "Invalid URI for update: " + uri
            );
        }

        if (values == null) {
            throw new IllegalArgumentException(
                    "ContentValues cannot be null"
            );
        }

        String name = values.getAsString("name");

        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "User name cannot be empty"
            );
        }

        long id = ContentUris.parseId(uri);

        int rows = userDao.updateName(id, name.trim());

        getContext().getContentResolver()
                .notifyChange(CONTENT_URI, null);

        return rows;
    }

    // DELETE DATA
    @Override
    public int delete(Uri uri, String selection,
                      String[] selectionArgs) {

        if (URI_MATCHER.match(uri) != USER_ID) {
            throw new IllegalArgumentException(
                    "Invalid URI for delete: " + uri
            );
        }

        long id = ContentUris.parseId(uri);

        int rows = userDao.deleteById(id);

        getContext().getContentResolver()
                .notifyChange(CONTENT_URI, null);

        return rows;
    }
}