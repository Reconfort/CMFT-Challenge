package creator.com.cmft.servlet;

import com.google.gson.Gson;
import creator.com.cmft.model.FuelEntry;
import creator.com.cmft.model.FuelStats;
import creator.com.cmft.services.CarService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Map;

@WebServlet(urlPatterns = {"/api/cars/*"})
public class FuelServlet extends HttpServlet {
    private CarService carService;
    private Gson gson;

    @Override
    public void init() throws ServletException {
        carService = CarService.getInstance();
        gson = new Gson();
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        try {
            // Extract car ID from URL path: /api/cars/{id}/fuel
            String requestURI = req.getRequestURI();
            
            // Check if the path ends with /fuel to ensure we're handling the right endpoint
            if (!requestURI.endsWith("/fuel")) {
                resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            
            String[] pathParts = requestURI.split("/");
            
            // Find the index of "cars" and get the next part as carId
            // URL format: /backend/api/cars/{id}/fuel
            int carsIndex = -1;
            for (int i = 0; i < pathParts.length; i++) {
                if ("cars".equals(pathParts[i]) && i + 1 < pathParts.length) {
                    carsIndex = i;
                    break;
                }
            }
            if (carsIndex == -1 || carsIndex + 1 >= pathParts.length) {
                throw new IllegalArgumentException("Invalid URL format");
            }
            Long carId = Long.parseLong(pathParts[carsIndex + 1]);

            // Read request body
            StringBuilder sb = new StringBuilder();
            BufferedReader reader = req.getReader();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }

            // Parse JSON
            Map<String, Object> fuelData = gson.fromJson(sb.toString(), Map.class);
            double liters = (Double) fuelData.get("liters");
            double price = (Double) fuelData.get("price");
            int adometer = ((Double) fuelData.get("adometer")).intValue();

            // Add fuel entry
            FuelEntry entry = carService.addFuelEntry(carId, liters, price, adometer);

            if (entry == null) {
                resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                PrintWriter out = resp.getWriter();
                out.print("{\"error\": \"Car not found\"}");
                out.flush();
                return;
            }

            // Send response
            resp.setStatus(HttpServletResponse.SC_CREATED);
            PrintWriter out = resp.getWriter();
            out.print(gson.toJson(entry));
            out.flush();
        } catch (Exception e){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            PrintWriter out = resp.getWriter();
            out.print("{\"error\": \"Invalid request data\"}");
            out.flush();
        }
    }
}
