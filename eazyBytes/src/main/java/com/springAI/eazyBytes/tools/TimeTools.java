package com.springAI.eazyBytes.tools;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

@Component
public class TimeTools {

    private static final Logger logger = LoggerFactory.getLogger(TimeTools.class);

    // Tool to get the current date and time in ISO 8601 format
    //Tool annotation is used to define a tool that can be called by the chat client.
    // The name and description of the tool are provided as parameters to the annotation.
    @Tool(name = "getCurrentDateTime",
            description = "Returns the current date and time in ISO 8601 format."
    )
    public String getCurrentTime() {
        return LocalTime.now().toString();
    }

    @Tool(name = "getCurrentDateTimeForZone",
            description = "Returns the current date and time for a given time zone in ISO 8601 format."
    )
    public String getCurrentTimeForZone(
            @ToolParam(description = "Value representing the timezone") String timeZone) {
        try {
            logger.info("Fetching current date and time for time zone: {}", timeZone);
            return LocalTime.now(ZoneId.of(timeZone)).toString();
        } catch (Exception e) {
            logger.error("Invalid time zone ID: {}", timeZone, e);
            return "Invalid time zone ID: " + timeZone;
        }
    }

}
