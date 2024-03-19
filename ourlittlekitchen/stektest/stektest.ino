/*
  ArduinoMqttClient - WiFi Advanced Callback

  This example connects to a MQTT broker and subscribes to a single topic,
  it also publishes a message to another topic every 10 seconds.
  When a message is received it prints the message to the Serial Monitor,
  it uses the callback functionality of the library.

  It also demonstrates how to set the will message, get/set QoS, 
  duplicate and retain values of messages.

  The circuit:
  - Arduino MKR 1000, MKR 1010 or Uno WiFi Rev2 board

  This example code is in the public domain.
*/

#include <ArduinoMqttClient.h>
#if defined(ARDUINO_SAMD_MKRWIFI1010) || defined(ARDUINO_SAMD_NANO_33_IOT) || defined(ARDUINO_AVR_UNO_WIFI_REV2)
  #include <WiFiNINA.h>
#elif defined(ARDUINO_SAMD_MKR1000)
  #include <WiFi101.h>
#elif defined(ARDUINO_ARCH_ESP8266)
  #include <ESP8266WiFi.h>
#elif defined(ARDUINO_PORTENTA_H7_M7) || defined(ARDUINO_NICLA_VISION) || defined(ARDUINO_ARCH_ESP32) || defined(ARDUINO_GIGA) || defined(ARDUINO_OPTA)
  #include <WiFi.h>
#elif defined(ARDUINO_PORTENTA_C33)
  #include <WiFiC3.h>
#elif defined(ARDUINO_UNOR4_WIFI)
  #include <WiFiS3.h>
#endif

//#include "arduino_secrets.h" denna hittades inte när jag kör koden så jag lägger in det manuelltyy
///////please enter your sensitive data in the Secret tab/arduino_secrets.h

//char ssid[] = SECRET_SSID;    // your network SSID (name)
//char pass[] = SECRET_PASS; 
//När detta fungerar så kan vi ta bort raderna nedan
char ssid[] = "VR-Lab";    // your network SSID (name)
char pass[] = "wifivrlab1";    // your network password (use for WPA, or use as key for WEP)

// To connect with SSL/TLS:
// 1) Change WiFiClient to WiFiSSLClient.
// 2) Change port value from 1883 to 8883.
// 3) Change broker value to a server with a known SSL/TLS root certificate 
//    flashed in the WiFi module.

#define LED_GREEN   11
#define LED_RED     10
#define JOYSTICK_X  A0
#define JOYSTICK_Y  A1

WiFiClient wifiClient;
MqttClient mqttClient(wifiClient);

const char broker[]    = "broker.hivemq.com";
int        port        = 1883;
const char willTopic[] = "arduino/will";
const char inTopic[]   = "mamn01/LOKI/android";
const char outTopic[]  = "mamn01/LOKI/arduino";

const long interval = 10000;
unsigned long previousMillis = 0;


//------------- OUR CONSTANTS ------------
const int yAccs = A0;  // the number of the yAccs pin
const int xAccs = A1;  // the number of the xAccs pin
const int yled = 11; 
const int xled = 10; 
//byte buttonState = digitalRead(button);  // variable for reading the pushbutton status (LOW = pressed)

void setup() {
  //Initialize serial and wait for port to open:
  Serial.begin(9600);
  while (!Serial) {
    ; // wait for serial port to connect. Needed for native USB port only
  }

  // attempt to connect to WiFi network:
  Serial.print("Attempting to connect to WPA SSID: ");
  Serial.println(ssid);
  while (WiFi.begin(ssid, pass) != WL_CONNECTED) {
    // failed, retry
    Serial.print(".");
    delay(5000);
  }

  Serial.println("You're connected to the network");


  //--------------------OUR PART

  //attachInterrupt(digitalToInterrupt(button), makeCoffee, LOW)
  Serial.begin(9600);
  pinMode(yAccs, INPUT);
  pinMode(xAccs, INPUT);
  pinMode(yled, OUTPUT);
  pinMode(xled, OUTPUT);
  Serial.println("we gucci");
  
}

bool retained = false;
int qos = 1;
bool dup = false;

String payload;

void loop() {
  // to avoid having delays in loop, we'll use the strategy from BlinkWithoutDelay
  // see: File -> Examples -> 02.Digital -> BlinkWithoutDelay for more info

  int y = analogRead(yAccs);
  int x = analogRead(xAccs);
  String dispX = "X value is: ";
  String dispY = "Y value is: ";
  Serial.println(dispX + x);
  Serial.println(dispY + y);

  if(analogRead(xAccs) > 600){
    //Serial.println("x is high. It is: " + xAccs);
    digitalWrite(LED_GREEN, HIGH);
  } else {
    digitalWrite(LED_GREEN, LOW);
  }

  if(analogRead(yAccs) > 600){
    Serial.println("y is high. It is: " + yAccs);
    digitalWrite(LED_RED, HIGH);
  } else {
    digitalWrite(LED_RED, LOW);
  }

  /*if (cupRemoved) {
    reset();
  }*/

  // send message, the Print interface can be used to set the message contents
  // in this case we know the size ahead of time, so the message payload can be streamed

}

