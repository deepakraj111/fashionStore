package com.fashionstore.util;

import java.sql.Connection;

public class DBConnectionTest {

    public static void main(String[] args) {

        System.out.println("Testing database connection...");

        Connection con = DBConnection.getConnection();

        if (con != null) {

            System.out.println("SUCCESS: Database connection is working!");

            try {
                con.close();
                System.out.println("Connection closed successfully!");
            } catch (Exception e) {
                e.printStackTrace();
            }

        } else {

            System.out.println("FAILED: Database connection is not working!");
        }
    }
}