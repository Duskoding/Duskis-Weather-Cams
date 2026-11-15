package duskis.weather.weather;

import com.andrewoid.apikeys.ApiKey;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.*;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import duskis.weather.WeatherAppController;
import duskis.weather.webcam.*;
import io.reactivex.rxjava3.core.Single;

import javax.swing.*;
import java.util.List;

class OpenWeatherMapTest {

    @Test
    void getWeatherLocation() {

        OpenWeatherMapService service = new OpenWeatherMapServiceFactory().create();

        ApiKey openweathermap = new ApiKey("openweathermap");
        String keyString = openweathermap.get();

        LocationResult[] locResult = service.getLocation("New York, NY , US", 1, keyString).blockingGet();

        LocationResult parse = locResult[0];
        assertEquals("New York", parse.name());
        assertEquals(40.7127281, parse.lat(), 0.1);
        assertEquals(-74.0060152, parse.lon(), 0.1);

        WeatherResult weatherResult = service.getWeather(parse.lat(), parse.lon(), "Imperial", keyString).blockingGet();
        assertNotNull(weatherResult);
        //hard to test weather as it changes
    }

    @Test
    void getWeatherLocationMock() {
        OpenWeatherMapService weatherservice = mock();
        WebCamService webcamservice = mock();
        JTextField name = mock();
        doReturn("Buffalo, NY").when(name).getText();
        JPanel picture = mock();
        JLabel lat = mock();
        JLabel lon = mock();
        JComboBox<String> unitMenu = mock();
        doReturn("Imperial").when(unitMenu).getSelectedItem();
        JLabel temp = mock();
        JLabel feelslike = mock();
        JLabel main = mock();
        JLabel description = mock();

        String keyString = new ApiKey("openweathermap").get();
        String keyString2 = new ApiKey("windy").get();

        LocationResult[] locations = {new LocationResult("Buffalo", 42.9, -78.9)};
        doReturn(Single.just(locations))
                .when(weatherservice).getLocation("Buffalo, NY, US", 1, keyString);
        //with a mock the weather does not change, so it can be tested
        WeatherResult weatherResult = new WeatherResult(
                List.of(new Weather("Clouds", "overcast clouds")),
                new Temperature(50.0, 47.0));
        doReturn(Single.just(weatherResult))
                .when(weatherservice).getWeather(42.9, -78.9, "imperial", keyString);
        //no webcams so the test does not download any pictures
        doReturn(Single.just(new WebCamResult(List.of(), null, null, 200)))
                .when(webcamservice).getWebcamImages("42.9,-78.9,10", "categories,images,location", 5, keyString2);

        WeatherAppController controller = new WeatherAppController(weatherservice, webcamservice,
                name, picture, lat, lon, unitMenu, temp, feelslike, main, description);

        controller.doSearch();

        //the search runs on a background thread, timeout waits up to a second for it
        verify(lat, timeout(1000)).setText("42.9");
        verify(lon, timeout(1000)).setText("-78.9");
        verify(temp, timeout(1000)).setText("50.0");
        verify(feelslike, timeout(1000)).setText("47.0");
        verify(main, timeout(1000)).setText("Clouds");
        verify(description, timeout(1000)).setText("overcast clouds");
    }
}