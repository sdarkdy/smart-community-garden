package com.smartcommunitygarden;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.List;

public class CSVServiceTest {

    private static final String MEMBER_A = "M991";
    private static final String MEMBER_B = "M992";
    private static final String ROLLBACK_MEMBER = "M990";

    public static void main(String[] args) {

        CSVService csv = new CSVService();
        MemberDAO memberDAO = new MemberDAO();

        Path folder = null;
        boolean safeToCleanup = false;
        int passed = 0;

        try {
            System.out.println("=== CSV DATABASE TEST ===");

            // Protect existing member records
            check(memberDAO.getMemberById(MEMBER_A) == null
                    && memberDAO.getMemberById(MEMBER_B) == null
                    && memberDAO.getMemberById(ROLLBACK_MEMBER) == null,
                    "Temporary member IDs are available");

            safeToCleanup = true;

            // Create temporary CSV directory
            folder = Files.createTempDirectory("garden_csv_test_");

            Path membersFile = folder.resolve("members.csv");
            Path plotsFile = folder.resolve("plots.csv");
            Path toolsFile = folder.resolve("tools.csv");
            Path importFile = folder.resolve("import_members.csv");
            Path rollbackFile = folder.resolve("rollback_test.csv");

            // TEST 1: Export members
            int membersExported = csv.exportMembers(membersFile);

            check(Files.exists(membersFile),
                    "Members CSV exported");
            passed++;

            check(Files.readString(membersFile)
                    .startsWith("member_id,full_name,phone_number,active"),
                    "Member CSV header is correct");
            passed++;

            System.out.println(
                    "Members exported: " + membersExported);

            // TEST 2: Export plots
            int plotsExported = csv.exportPlots(plotsFile);

            check(Files.exists(plotsFile),
                    "Garden plots CSV exported");
            passed++;

            System.out.println(
                    "Plots exported: " + plotsExported);

            // TEST 3: Export tools
            int toolsExported = csv.exportTools(toolsFile);

            check(Files.exists(toolsFile),
                    "Gardening tools CSV exported");
            passed++;

            System.out.println(
                    "Tools exported: " + toolsExported);

            // TEST 4: Create and import valid CSV
            Files.write(importFile, List.of(
                    "member_id,full_name,phone_number,active",
                    "M991,\"CSV, Test Member\",+971501111111,true",
                    "M992,Second CSV Member,+971502222222,false"
            ), StandardCharsets.UTF_8);

            int imported = csv.importMembers(importFile);

            check(imported == 2,
                    "Two members imported successfully");
            passed++;

            check(memberDAO.getMemberById(MEMBER_A) != null,
                    "First member saved in MySQL");
            passed++;

            check(memberDAO.getMemberById(MEMBER_B) != null,
                    "Second member saved in MySQL");
            passed++;

            check("CSV, Test Member".equals(
                    memberDAO.getMemberById(MEMBER_A).getFullName()),
                    "Quoted comma parsed correctly");
            passed++;

            check(!memberDAO.getMemberById(MEMBER_B).isActive(),
                    "Inactive member status imported correctly");
            passed++;

            // TEST 5: Duplicate ID must fail
            boolean duplicateRejected = false;

            try {
                csv.importMembers(importFile);
            } catch (SQLException e) {
                duplicateRejected = true;
            }

            check(duplicateRejected,
                    "Duplicate member IDs rejected");
            passed++;

            // TEST 6: Real rollback after a successful INSERT
            //
            // First row: M990 is new, so INSERT succeeds.
            // Second row: M991 already exists, so INSERT fails.
            // Expected: MySQL rolls back M990.
            Files.write(rollbackFile, List.of(
                    "member_id,full_name,phone_number,active",
                    "M990,Rollback Test,+971503333333,true",
                    "M991,Duplicate Member,+971504444444,true"
            ), StandardCharsets.UTF_8);

            boolean transactionFailed = false;

            try {
                csv.importMembers(rollbackFile);
            } catch (SQLException e) {
                transactionFailed = true;
            }

            check(transactionFailed,
                    "Transaction failure detected");
            passed++;

            check(memberDAO.getMemberById(ROLLBACK_MEMBER) == null,
                    "ROLLBACK: First inserted member was undone");
            passed++;

            check("CSV, Test Member".equals(
                    memberDAO.getMemberById(MEMBER_A).getFullName()),
                    "Existing member remained unchanged");
            passed++;

            System.out.println(
                    "\n=== ALL " + passed + " CSV CHECKS PASSED ===");

        } catch (SQLException | IOException | RuntimeException e) {
            System.out.println("TEST FAILED: " + e.getMessage());

        } finally {

            if (safeToCleanup) {
                try {
                    memberDAO.deleteMember(ROLLBACK_MEMBER);
                    memberDAO.deleteMember(MEMBER_A);
                    memberDAO.deleteMember(MEMBER_B);

                    System.out.println(
                            "Temporary database records cleaned.");

                } catch (SQLException e) {
                    System.out.println(
                            "DATABASE CLEANUP FAILED: "
                            + e.getMessage());
                }
            }

            if (folder != null) {
                try (var files = Files.list(folder)) {
                    for (Path file : files.toList()) {
                        Files.deleteIfExists(file);
                    }

                    Files.deleteIfExists(folder);

                    System.out.println(
                            "Temporary CSV files cleaned.");

                } catch (IOException e) {
                    System.out.println(
                            "FILE CLEANUP FAILED: "
                            + e.getMessage());
                }
            }
        }
    }

    private static void check(
            boolean condition, String description) {

        if (!condition) {
            throw new IllegalStateException(
                    "FAILED: " + description);
        }

        System.out.println("PASS: " + description);
    }
}
