package local.thor.dockaudio;

enum Status {
    OFF("Monitoring off", "Enable monitoring to start automatically when you dock."),
    WAITING("Waiting for HDMI", "Connect your dock to start the silent stream."),
    STARTING("Connecting", "Checking the audio route to your display."),
    ACTIVE("HDMI active", "The silent stream is running. Play a game to check TV sound."),
    OTHER("Another output is active", "Select HDMI for media playback. Monitoring will retry automatically."),
    RETRY("Reconnecting", "Android couldn’t open the stream. Monitoring will retry automatically."),
    STOPPED("Monitoring stopped", "Open the app again to restart monitoring.");

    final String title;
    final String detail;

    Status(String title, String detail) {
        this.title = title;
        this.detail = detail;
    }
}
