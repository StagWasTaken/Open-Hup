# OpenHup

Simple smart camera overlay that analyzes your cameras and sends you notifications based on configurable skills.

<img src="demo.jpg" width="390" height="408">

## How it works

- OpenHup opens your RTSP stream, and each skill collects notifications to send
- OpenHup analyzes those notifications, with context put in your config file to remove junk and duplicates, and to ensure formatting is correct
- OpenHup pushes notifications to defined systems

## Usage
Download the jar, put skills in your skill folder (some are predefined as examples, you can make whatever skills with whatever personality), and make a config yaml
<br>
`java -jar OpenHup.jar config.yaml`

## Limitations (for now)

- Ntfy is currently the only notification server supported, and required for now
  - Pull requests that add integrations should be optional, defined in config
- Only supports RTSP streams. Most cameras should have workarounds if they do not natively support it (like [neolink](https://github.com/thirtythreeforty/neolink))
- Only supports Ollama servers, and required for now
  - Pull requests that add integrations should be optional, defined in config
- Requires ffmpeg to be installed. 

### Closing notes
This is inspired by [Hup](https://www.withhup.com/), which is probably a less janky solution if you don't already have cameras. This project is meant as a hup-alternative to ingest on top their already set-up camera network.
<br>
If you are a Hup dev and want me to change the name let me know