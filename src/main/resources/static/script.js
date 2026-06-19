const form = document.getElementById("search-form");
const input = document.getElementById("city-input");
const result = document.getElementById("result");
const status = document.getElementById("status");

const cityEl = document.getElementById("city");
const tempEl = document.getElementById("temp");
const feelsLikeEl = document.getElementById("feels-like");
const humidityEl = document.getElementById("humidity");
const descriptionEl = document.getElementById("description");
const windEl = document.getElementById("wind");

form.addEventListener("submit", (event) => {
    event.preventDefault();
    const city = input.value.trim();
    if (city) {
        searchWeather(city);
    }
});

async function searchWeather(city) {
    showStatus("Loading...");
    result.classList.add("hidden");

    try {
        const response = await fetch(`/api/weather?city=${encodeURIComponent(city)}`);

        if (!response.ok) {
            // Backend returns a JSON error body with a "message" field.
            const error = await response.json().catch(() => null);
            const message = error && error.message
                ? error.message
                : "Something went wrong. Please try again.";
            showError(message);
            return;
        }

        const data = await response.json();
        showWeather(data);
    } catch (err) {
        showError("Could not reach the server. Please try again.");
    }
}

function showWeather(data) {
    cityEl.textContent = data.city;
    tempEl.textContent = `${Math.round(data.temperature)}°C`;
    feelsLikeEl.textContent = `Feels like: ${Math.round(data.feelsLike)}°C`;
    humidityEl.textContent = `Humidity: ${data.humidity}%`;
    descriptionEl.textContent = `Condition: ${data.description}`;
    windEl.textContent = `Wind: ${data.windSpeed} m/s`;

    hideStatus();
    result.classList.remove("hidden");
}

function showStatus(message) {
    status.textContent = message;
    status.classList.remove("error", "hidden");
}

function showError(message) {
    result.classList.add("hidden");
    status.textContent = message;
    status.classList.remove("hidden");
    status.classList.add("error");
}

function hideStatus() {
    status.classList.add("hidden");
    status.classList.remove("error");
}
