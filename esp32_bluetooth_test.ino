#include "BluetoothSerial.h"

BluetoothSerial SerialBT;

void setup() {
  Serial.begin(115200);

  if (!SerialBT.begin("ESP32_TEST")) {
    Serial.println("Bluetooth init failed");
    while (true) {
      delay(1000);
    }
  }

  Serial.println("Bluetooth ready. Device name: ESP32_TEST");
}

void loop() {
  static bool wasConnected = false;

  bool isConnected = SerialBT.hasClient();
  if (isConnected && !wasConnected) {
    Serial.println("Device Connected");
  }
  wasConnected = isConnected;

  if (SerialBT.available()) {
    String incoming = SerialBT.readStringUntil('\n');
    incoming.trim();

    if (incoming.length() > 0) {
      Serial.print("Received from mobile: ");
      Serial.println(incoming);
      SerialBT.println("Received");
    }
  }

  delay(20);
}
