package creator.com.cmft.servlet;

import com.google.gson.Gson;
import creator.com.cmft.model.Car;
import creator.com.cmft.services.CarService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import java.util.Map;

@WebServlet("/api/cars")
public class CarServlet extends HttpServlet {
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

        try{
            // Request body
            StringBuilder sb = new StringBuilder();
            BufferedReader reader = req.getReader();
            String line;
            while((line = reader.readLine()) != null){
                sb.append(line);
            }

            //Parse JSON
            Map<String, Object> carData = gson.fromJson(sb.toString(), Map.class);
            String brand = (String) carData.get("brand");
            String model = (String) carData.get("model");
            int year = ((Double) carData.get("year")).intValue();

            //create car
            Car car = carService.createCar(brand, model, year);

            //send response
            resp.setStatus(HttpServletResponse.SC_CREATED);
            PrintWriter out = resp.getWriter();
            out.print(gson.toJson(car));
            out.flush();
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            PrintWriter out = resp.getWriter();
            out.print("{\"error\": \"Invalid request data\"}");
            out.flush();
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        List<Car> cars = carService.getAllCars();

        resp.setStatus(HttpServletResponse.SC_OK);
        PrintWriter out = resp.getWriter();
        out.print(gson.toJson(cars));
        out.flush();
    }

}