package models;

import org.jspecify.annotations.NonNull;

public record User(String name, String role, String email, String password) {
    @Override
    public @NonNull String toString() {
        return role;
    }
}