package com.smartcommunitygarden;

import java.sql.SQLException;

public class ResourceDAOTest {

    public static void main(String[] args) {

        ResourceDAO dao = new ResourceDAO();

        try {
            System.out.println("=== RESOURCE CRUD TEST ===");

            // Avoid overwriting existing records
            if (dao.getPlotById("G999") != null
                    || dao.getToolById("T999") != null) {
                System.out.println(
                        "Test IDs already exist. Test stopped.");
                return;
            }

            // CREATE
            GardenPlot plot = new GardenPlot(
                    "G999", "Test Garden", 15.0, "Vegetables");

            GardeningTool tool = new GardeningTool(
                    "T999", "Test Shovel", "Hand Tool");

            System.out.println("CREATE PLOT: "
                    + dao.addPlot(plot));

            System.out.println("CREATE TOOL: "
                    + dao.addTool(tool));

            // READ
            GardenPlot savedPlot = dao.getPlotById("G999");
            GardeningTool savedTool = dao.getToolById("T999");

            System.out.println("READ PLOT: "
                    + savedPlot.getName());

            System.out.println("READ TOOL: "
                    + savedTool.getName());

            // UPDATE
            savedPlot.setName("Updated Garden");
            savedTool.setName("Updated Shovel");

            System.out.println("UPDATE PLOT: "
                    + dao.updatePlot(savedPlot));

            System.out.println("UPDATE TOOL: "
                    + dao.updateTool(savedTool));

            // VERIFY UPDATES
            System.out.println("UPDATED PLOT: "
                    + dao.getPlotById("G999").getName());

            System.out.println("UPDATED TOOL: "
                    + dao.getToolById("T999").getName());

            // DELETE
            System.out.println("DELETE PLOT: "
                    + dao.deletePlot("G999"));

            System.out.println("DELETE TOOL: "
                    + dao.deleteTool("T999"));

            // VERIFY DELETION
            System.out.println("PLOT REMOVED: "
                    + (dao.getPlotById("G999") == null));

            System.out.println("TOOL REMOVED: "
                    + (dao.getToolById("T999") == null));

            System.out.println("=== TEST COMPLETED ===");

        } catch (SQLException | IllegalStateException e) {
            System.out.println("TEST FAILED: " + e.getMessage());
        }
    }
}