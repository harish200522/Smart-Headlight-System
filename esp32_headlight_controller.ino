#include "BluetoothSerial.h"

BluetoothSerial SerialBT;

const int LDR_PIN = 25;  // Digital LDR module output: 1=dark, 0=bright
const int HIGH_BEAM_PIN = 26;
const int LOW_BEAM_PIN = 27;
const int FOG_LIGHT_PIN = 14;

bool highBeamOn = false;
bool lowBeamOn = false;
bool fogLightOn = false;
bool autoMode = true;

unsigned long lastTelemetryMs = 0;

void applyOutputs() {
  digitalWrite(HIGH_BEAM_PIN, highBeamOn ? HIGH : LOW);
  digitalWrite(LOW_BEAM_PIN, lowBeamOn ? HIGH : LOW);
  digitalWrite(FOG_LIGHT_PIN, fogLightOn ? HIGH : LOW);
}

void processCommand(char cmd) {
  switch (cmd) {
    case 'H':
      autoMode = false;
      highBeamOn = true;
      lowBeamOn = false;
      break;
    case 'h':
      autoMode = false;
      highBeamOn = false;
      break;

    case 'L':
      autoMode = false;
      lowBeamOn = true;
      highBeamOn = false;
      break;
    case 'l':
      autoMode = false;
      lowBeamOn = false;
      break;

    case 'F':
      fogLightOn = true;
      break;
    case 'f':
      fogLightOn = false;
      break;

    // Compatibility with older fog-only mobile control
    case '1':
      fogLightOn = true;
      break;
    case '0':
      fogLightOn = false;
      break;

    // Optional: switch back to automatic LDR control from app/serial terminal
    case 'A':
    case 'a':
      autoMode = true;
      break;

    // Manual mode command from app
    case 'M':
    case 'm':
      autoMode = false;
      break;

    default:
      return;
  }

  applyOutputs();
  Serial.printf("CMD: %c | AUTO=%d H=%d LB=%d FL=%d\n", cmd, autoMode, highBeamOn, lowBeamOn, fogLightOn);
}

void sendTelemetry() {
  int ldrValue = digitalRead(LDR_PIN);
  float lightLux = (ldrValue == 1) ? 120.0f : 920.0f;
  float fogLevel = fogLightOn ? 35.0f : 8.0f;
  float batteryVoltage = 12.6f;

  String payload =
      "L:" + String(lightLux, 1) +
      ",F:" + String(fogLevel, 1) +
      ",V:" + String(batteryVoltage, 2) +
      ",H:" + String(highBeamOn ? 1 : 0) +
      ",LB:" + String(lowBeamOn ? 1 : 0) +
      ",FL:" + String(fogLightOn ? 1 : 0);

  SerialBT.println(payload);
  Serial.println(payload);
}

void setup() {
  Serial.begin(115200);

  pinMode(LDR_PIN, INPUT);
  pinMode(HIGH_BEAM_PIN, OUTPUT);
  pinMode(LOW_BEAM_PIN, OUTPUT);
  pinMode(FOG_LIGHT_PIN, OUTPUT);
  applyOutputs();

  if (!SerialBT.begin("ESP32_CAR")) {
    Serial.println("Bluetooth init failed");
    while (true) {
      delay(1000);
    }
  }

  Serial.println("Bluetooth ready: ESP32_CAR");
}

void loop() {
  while (SerialBT.available()) {
    char cmd = (char)SerialBT.read();
    processCommand(cmd);
  }

  if (autoMode) {
    int ldrValue = digitalRead(LDR_PIN);
    if (ldrValue == 1) {
      highBeamOn = true;
      lowBeamOn = false;
    } else {
      highBeamOn = false;
      lowBeamOn = true;
    }
    applyOutputs();
  }

  if (millis() - lastTelemetryMs >= 1000) {
    lastTelemetryMs = millis();
    sendTelemetry();
  }

  delay(10);
}
