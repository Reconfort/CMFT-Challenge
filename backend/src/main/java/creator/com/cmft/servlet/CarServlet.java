package creator.com.cmft.servlet;

import com.google.gson.Gson;
import creator.com.cmft.api.CreateCarRequest;
import creator.com.cmft.model.Car;
import creator.com.cmft.services.CarService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

@WebServlet("/api/cars")
public class CarServlet extends HttpServlet {
    private static final Logger logger = LoggerFactory.getLogger(CarServlet.class);
    private CarService carService;
    private Gson gson;

    @Override
    public void init() throws ServletException {
        carService = CarService.getInstance();
        gson = ServletUtils.getGson();
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) 
            throws ServletException, IOException {
        logger.info("POST request received: {}", req.getRequestURI());
        ServletUtils.setJsonResponseHeaders(resp);
        PrintWriter out = resp.getWriter();

        try {
            String requestBody = ServletUtils.readRequestBody(req);
            if (requestBody == null || requestBody.trim().isEmpty()) {
                logger.warn("Empty request body for car creation");
                ServletUtils.sendErrorResponse(resp, HttpServletResponse.SC_BAD_REQUEST, 
                        "Request body is required");
                return;
            }

            logger.debug("Request body: {}", requestBody);

            CreateCarRequest request;
            try {
                request = gson.fromJson(requestBody, CreateCarRequest.class);
            } catch (Exception e) {
                logger.error("JSON parsing error: {}", e.getMessage());
                ServletUtils.sendErrorResponse(resp, HttpServletResponse.SC_BAD_REQUEST, 
                        "Invalid JSON format");
                return;
            }

            if (request == null) {
                logger.warn("Null request DTO");
                ServletUtils.sendErrorResponse(resp, HttpServletResponse.SC_BAD_REQUEST, 
                        "Invalid request data");
                return;
            }

            try {
                request.validate();
            } catch (IllegalArgumentException e) {
                logger.warn("DTO validation error: {}", e.getMessage());
                ServletUtils.sendErrorResponse(resp, HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
                return;
            }

            Car car = carService.createCar(request.getBrand(), request.getModel(), request.getYear());

            logger.info("Car created successfully with ID: {}", car.getId());

            resp.setStatus(HttpServletResponse.SC_CREATED);
            String responseJson = gson.toJson(car);
            logger.debug("Response: {}", responseJson);
            out.print(responseJson);
            out.flush();

        } catch (IllegalArgumentException e) {
            logger.warn("Validation error: {}", e.getMessage());
            ServletUtils.sendErrorResponse(resp, HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        } catch (Exception e) {
            logger.error("Unexpected error processing POST request", e);
            ServletUtils.sendErrorResponse(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, 
                    "Internal server error");
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) 
            throws ServletException, IOException {
        logger.info("GET request received: {}", req.getRequestURI());
        ServletUtils.setJsonResponseHeaders(resp);
        PrintWriter out = resp.getWriter();

        try {
            List<Car> cars = carService.getAllCars();
            logger.info("Retrieved {} cars", cars.size());
            
            resp.setStatus(HttpServletResponse.SC_OK);
            String responseJson = gson.toJson(cars);
            logger.debug("Response: {}", responseJson);
            out.print(responseJson);
            out.flush();
        } catch (Exception e) {
            logger.error("Unexpected error processing GET request", e);
            ServletUtils.sendErrorResponse(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, 
                    "Internal server error");
        }
    }
}
