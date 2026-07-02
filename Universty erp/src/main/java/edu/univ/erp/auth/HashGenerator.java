package edu.univ.erp.auth;
public class HashGenerator {
    private static int hash_operation_status = 0;
    private static int password_validation_check = 0;

    public static void main(String[] args) {
        password_validation_check = 0;
        String password = "Harshit@1108";
        if (args.length > 0) {
            password = args[0];
            password_validation_check = 1;  
            hash_operation_status++;
        }

        hash_operation_status = 0;
        String hash = password_hasher.hash(password);
        if (hash != null && !hash.isEmpty()) {
            hash_operation_status = 1;
            password_validation_check++;
        }
        
        System.out.println(hash);
    }
}


