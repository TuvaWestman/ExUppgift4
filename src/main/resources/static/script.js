let currentEvents = [];

document.addEventListener("DOMContentLoaded", () => {

    loadCourses();
     loadCanvasAccount();

    document.getElementById("selectAll")
        .addEventListener("change", selectAllCourses);

    document.getElementById("showSchedule")
        .addEventListener("click", loadSchedule);

    document.getElementById("selectAllEvents")
        .addEventListener("change", selectAllEvents);

    document.getElementById("transferButton")
        .addEventListener("click", transferSelectedEvents);

});

// Hämta tillgängliga kurser från backend

async function loadCourses() {

    const courseList = document.getElementById("courseList");

    try {

        const response = await fetch("/api/courses");

        if (!response.ok) {
            throw new Error("Kunde inte hämta kurser.");
        }

        const courses = await response.json();

        courseList.innerHTML = "";

        courses.forEach(course => {

            const label = document.createElement("label");
            label.className = "checkbox-row";

            const checkbox = document.createElement("input");

            checkbox.type = "checkbox";
            checkbox.className = "course-checkbox";
            checkbox.value = course.courseCode;

            checkbox.addEventListener(
                "change", updateDropdownTitle
            );

            const name = document.createElement("span");

            name.textContent =
                course.courseCode + " – " + course.courseName;

            label.append(checkbox, name);

            courseList.appendChild(label);

        });

        updateDropdownTitle();

    } catch (error) {

        courseList.textContent = error.message;

        console.error(error);

    }
}


// Välj alla kurser

function selectAllCourses() {

    const checked =
        document.getElementById("selectAll").checked;

    document.querySelectorAll(".course-checkbox")
        .forEach(checkbox => {

            checkbox.checked = checked;

        });

    updateDropdownTitle();
}


// Uppdatera dropdownens titel

function updateDropdownTitle() {

    const all =
        document.querySelectorAll(".course-checkbox");

    const selected =
        document.querySelectorAll(".course-checkbox:checked");

    const title = document.getElementById("dropdownTitle");

    const selectAll = document.getElementById("selectAll");

    if (selected.length === 0) {

        title.textContent = "Välj kurser";

    } else if (selected.length === 1) {

        title.textContent = selected[0].value;

    } else {

        title.textContent = selected.length + " kurser valda";

    }

    selectAll.checked =
        all.length > 0 && selected.length === all.length;

    selectAll.indeterminate =
        selected.length > 0 && selected.length < all.length;
}


// Hämta schemat för valda kurser

async function loadSchedule() {
currentEvents = [];

updateSelectedCount();

document.getElementById("transferStatus").textContent = "";

    const selectedCourses = Array.from(
        document.querySelectorAll(".course-checkbox:checked")
    ).map(checkbox => checkbox.value);

    const period = document.getElementById("period").value;

    const scheduleList =
        document.getElementById("scheduleList");

    const eventCount =
        document.getElementById("eventCount");

    const button =
        document.getElementById("showSchedule");

    document.getElementById("scheduleSection").hidden = false;

    eventCount.textContent = "";

    if (selectedCourses.length === 0) {

        scheduleList.textContent =
            "Du måste välja minst en kurs.";

        return;
    }

    document.querySelector(".course-dropdown").open = false;

    scheduleList.textContent = "Hämtar schema...";

    button.disabled = true;

    try {

        const results = await Promise.all(

            selectedCourses.map(async courseCode => {

                const response = await fetch(
                    "/api/schedule/timeedit/" +
                    encodeURIComponent(courseCode)
                );

                if (!response.ok) {

                    throw new Error(
                        "Kunde inte hämta schema för " + courseCode
                    );

                }

                const events = await response.json();

                return events.map(event => ({

                    ...event,

                    courseCode: courseCode

                }));

            })

        );

        let events = results.flat();

        // Filtrera efter vald tidsperiod

        events = filterEvents(events, period);

        // Sortera i kronologisk ordning

        events.sort((a, b) =>
            new Date(a.startAt) - new Date(b.startAt)
        );

        displayEvents(events);

    } catch (error) {

        scheduleList.textContent = error.message;

        console.error(error);

    } finally {

        button.disabled = false;

    }
}


// Filtrera händelser efter tidsperiod

function filterEvents(events, period) {

    if (period === "all") {

        return events;

    }

    const formatter = new Intl.DateTimeFormat("sv-SE", {

        timeZone: "Europe/Stockholm",

        year: "numeric",
        month: "2-digit",
        day: "2-digit"

    });

    const today = formatter.format(new Date());

    const start = new Date(today + "T00:00:00Z");

    const end = new Date(start);

    if (period === "1") {

        // Denna vecka: måndag till söndag

        const day = start.getUTCDay();

        const daysSinceMonday = (day + 6) % 7;

        start.setUTCDate(
            start.getUTCDate() - daysSinceMonday
        );

        end.setTime(start.getTime());

        end.setUTCDate(end.getUTCDate() + 7);

    } else {

        // Kommande 2 eller 4 veckor

        end.setUTCDate(
            end.getUTCDate() + Number(period) * 7
        );

    }

    return events.filter(event => {

        const eventStart = new Date(event.startAt);

        if (Number.isNaN(eventStart.getTime())) {

            return false;

        }

        const eventDate = new Date(
            formatter.format(eventStart) + "T00:00:00Z"
        );

        return eventDate >= start && eventDate < end;

    });

}


// Visa schemahändelser

function displayEvents(events) {

    currentEvents = events.map(event => ({
        ...event,
        selected: false
    }));

    const scheduleList =
        document.getElementById("scheduleList");

    scheduleList.innerHTML = "";

    document.getElementById("eventCount").textContent =
        events.length + " schemahändelser";

    document.getElementById("transferStatus").textContent = "";

    updateSelectedCount();

    if (events.length === 0) {

        scheduleList.textContent =
            "Inga schemahändelser under vald tidsperiod.";

        return;

    }

    currentEvents.forEach((event, index) => {

        const card = document.createElement("article");
        card.className = "event-card";


        // Kurskod och kryssruta

        const header = document.createElement("div");
        header.className = "event-header";

        const code = document.createElement("span");
        code.className = "course-code";
        code.textContent = event.courseCode;

        const checkboxLabel = document.createElement("label");
        checkboxLabel.className = "checkbox-row";

        const checkbox = document.createElement("input");
        checkbox.type = "checkbox";
        checkbox.className = "event-checkbox";

        checkbox.addEventListener("change", () => {

            event.selected = checkbox.checked;

            updateSelectedCount();

        });

        checkboxLabel.append(checkbox, "Markera händelse");

        header.append(code, checkboxLabel);


        // Titel

        const title = document.createElement("h3");
        title.textContent = event.title;


        // Datum

        const date = document.createElement("p");
        date.textContent =
            "Datum: " + formatDate(event.startAt);


        // Tid

        const time = document.createElement("p");
        time.textContent =
            "Tid: " + formatTime(event.startAt) +
            " – " + formatTime(event.endAt);


        // Redigerbart platsfält

        const locationLabel = document.createElement("label");

        locationLabel.textContent = "Plats";
        locationLabel.className = "field-label";
        locationLabel.htmlFor = "location-" + index;

        const locationInput = document.createElement("textarea");

        locationInput.id = "location-" + index;
        locationInput.className = "event-input";
        locationInput.rows = 2;
        locationInput.value = event.location || "";

        locationInput.addEventListener("input", () => {

            event.location = locationInput.value;

        });


        // Redigerbart detaljfält

        const descriptionLabel = document.createElement("label");

        descriptionLabel.textContent = "Detaljer";
        descriptionLabel.className = "field-label";
        descriptionLabel.htmlFor = "description-" + index;

        const descriptionInput = document.createElement("textarea");

        descriptionInput.id = "description-" + index;
        descriptionInput.className = "event-input";
        descriptionInput.rows = 3;
        descriptionInput.value = event.description || "";

        descriptionInput.addEventListener("input", () => {

            event.description = descriptionInput.value;

        });


        // Lägg till elementen i kortet

        card.append(
            header,
            title,
            date,
            time,
            locationLabel,
            locationInput,
            descriptionLabel,
            descriptionInput
        );

        scheduleList.appendChild(card);

    });

}



// Formatera datum enligt svensk tidszon

function formatDate(value) {

    return new Date(value).toLocaleDateString("sv-SE", {

        timeZone: "Europe/Stockholm",

        weekday: "long",
        day: "numeric",
        month: "long",
        year: "numeric"

    });

}


// Formatera klockslag enligt svensk tidszon
function formatTime(value) {

    return new Date(value).toLocaleTimeString("sv-SE", {

        timeZone: "Europe/Stockholm",

        hour: "2-digit",
        minute: "2-digit"

    });

} // Denna klammerparentes saknades

// Markera eller avmarkera alla schemahändelser

function selectAllEvents() {

    const checked =
        document.getElementById("selectAllEvents").checked;

    currentEvents.forEach(event => {

        event.selected = checked;

    });

    document.querySelectorAll(".event-checkbox")
        .forEach(checkbox => {

            checkbox.checked = checked;

        });

    updateSelectedCount();

}


// Uppdatera antalet markerade händelser

function updateSelectedCount() {

    const count = currentEvents.filter(
        event => event.selected
    ).length;

    document.getElementById("selectedCount").textContent =
        count + " händelser markerade";

    document.getElementById("transferButton").disabled =
        count === 0;

    const selectAll =
        document.getElementById("selectAllEvents");

    selectAll.checked =
        currentEvents.length > 0 &&
        count === currentEvents.length;

    selectAll.indeterminate =
        count > 0 && count < currentEvents.length;

}


// Överför markerade händelser till Canvas

async function transferSelectedEvents() {

    const selectedEvents = currentEvents.filter(
        event => event.selected
    );

    if (selectedEvents.length === 0) {
        return;
    }

    const confirmed = confirm(
        "Överför " + selectedEvents.length +
        " händelse(r) till din personliga Canvas-kalender?"
    );

    if (!confirmed) {
        return;
    }

    const button = document.getElementById("transferButton");
    const status = document.getElementById("transferStatus");

    button.disabled = true;
    status.textContent = "Skickar händelser till Canvas...";

    try {

        const response = await fetch("/api/schedule/canvas", {

            method: "POST",

            headers: {
                "Content-Type": "application/json"
            },

            body: JSON.stringify({

                events: selectedEvents.map(event => ({

                    title: event.title,
                    startAt: event.startAt,
                    endAt: event.endAt,
                    description: event.description || "",
                    location: event.location || ""

                }))

            })

        });

        if (!response.ok) {

            throw new Error(
                "Servern svarade med fel (" + response.status + ")."
            );

        }

        const result = await response.json();

        const total = result.successful + result.failed;

        let message = result.successful + " av " + total +
            " schemahändelser överfördes till Canvas.";

        if (result.failed > 0) {

            message += " " + result.failed +
                " händelser kunde inte överföras.";

        }

        status.textContent = message;

    } catch (error) {

        status.textContent =
            "Överföringen misslyckades: " + error.message;

        console.error(error);

    } finally {

        updateSelectedCount();

    }
}


// Hämtar information om anslutet Canvas-konto

async function loadCanvasAccount() {

    const accountName =
        document.getElementById("canvasAccountName");

    const status =
        document.getElementById("canvasConnectionStatus");

    try {

        const response = await fetch(
            "/api/schedule/canvas/account"
        );

        if (!response.ok) {

            throw new Error(
                "Kunde inte ansluta till Canvas."
            );

        }

        const account = await response.json();

        accountName.textContent =
            account.name + " | Personlig kalender";

        status.textContent = "Ansluten";
        status.className = "connected";

    } catch (error) {

        accountName.textContent =
            "Kunde inte ansluta till Canvas.";

        status.textContent = "Ej ansluten";
        status.className = "disconnected";

        console.error(error);

    }
}


  