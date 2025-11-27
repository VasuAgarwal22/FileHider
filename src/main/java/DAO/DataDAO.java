package DAO;

import db.MyConnection;
import model.Data;

import java.io.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DataDAO {
    public static List<Data> getAllFiles(String email) throws SQLException {
        String sql = "SELECT id, name, path FROM Data WHERE email = ? ORDER BY id";
        try (Connection connection = MyConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                List<Data> files = new ArrayList<>();
                while (rs.next()) {
                    int id = rs.getInt("id");
                    String name = rs.getString("name");
                    String path = rs.getString("path");
                    files.add(new Data(name, id, path));
                }
                return files;
            }
        }
    }

    public static int hide(Data file) throws SQLException, IOException {
        String sql = "INSERT INTO Data(name, path, email, bin_data) VALUES (?, ?, ?, ?)";

        File f = new File(file.getPath());
        if (!f.exists()) {
            System.out.println(" File not found: " + file.getPath());
            return 0;
        }

        try (Connection connection = MyConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             FileInputStream fis = new FileInputStream(f)) {

            ps.setString(1, file.getFileName());
            ps.setString(2, file.getPath());
            ps.setString(3, file.getEmail());
            ps.setBinaryStream(4, fis, f.length());

            int ans = ps.executeUpdate();
            fis.close();
            boolean deleted = f.delete();
            if (!deleted) {
                System.out.println("️ Could not delete file immediately: " + f.getAbsolutePath());
                f.deleteOnExit(); // delete when JVM closes
            } else {
                System.out.println(" File deleted from disk: " + f.getName());
            }

            if (ans > 0)
                System.out.println(" File hidden successfully in database.");

            return ans;
        }
    }
    public static boolean unhide(String email, int id) throws SQLException, IOException {
        String select = "SELECT name, path, bin_data FROM Data WHERE id = ? AND email = ?";

        try (Connection connection = MyConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(select)) {

            ps.setInt(1, id);
            ps.setString(2, email);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    // No record found → show available file list
                    System.out.println(" No file found for ID = " + id + " and email = " + email);
                    List<Data> available = getAllFiles(email);

                    if (available.isEmpty()) {
                        System.out.println("️ You have no hidden files.");
                    } else {
                        System.out.println("\n Available hidden files:");
                        for (Data d : available) {
                            System.out.println("  " + d.getId() + " → " + d.getFileName() + " (" + d.getPath() + ")");
                        }
                    }
                    return false;
                }

                // Retrieve file details
                String name = rs.getString("name");
                String path = rs.getString("path");

                // Read blob safely (Blob is not AutoCloseable)
                Blob blob = rs.getBlob("bin_data");
                try (InputStream in = blob.getBinaryStream()) {

                    File outFile = new File(path);
                    File parentDir = outFile.getParentFile();

                    // Ensure directory exists
                    if (parentDir != null && !parentDir.exists()) {
                        if (!parentDir.mkdirs()) {
                            System.out.println(" Could not create directory: " + parentDir.getAbsolutePath());
                        }
                    }

                    // Write data to file
                    try (FileOutputStream fos = new FileOutputStream(outFile)) {
                        byte[] buffer = new byte[8192];
                        int bytesRead;
                        while ((bytesRead = in.read(buffer)) != -1) {
                            fos.write(buffer, 0, bytesRead);
                        }
                    }
                }

                // Free blob memory
                blob.free();

                // Delete record from DB after restoring
                try (PreparedStatement del = connection.prepareStatement(
                        "DELETE FROM Data WHERE id = ? AND email = ?")) {
                    del.setInt(1, id);
                    del.setString(2, email);
                    del.executeUpdate();
                }

                System.out.println(" Successfully revealed: " + name + " → " + path);
                return true;
            }
        }
    }
}
