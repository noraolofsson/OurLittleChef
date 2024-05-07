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

//------------- OUR CONSTANTS ------------

#define LED_X 11
#define LED_Y 10
#define Y_ACCS_WHISK A0
#define X_ACCS_WHISK A1
#define FLIP A2
#define X_ACCS_FRY A3

// #include "arduino_secrets.h" denna hittades inte när jag kör koden så jag lägger in det manuelltyy
///////please enter your sensitive data in the Secret tab/arduino_secrets.h

// char ssid[] = SECRET_SSID;    // your network SSID (name)
// char pass[] = SECRET_PASS;
// När detta fungerar så kan vi ta bort raderna nedan
//char ssid[] = "VR-Lab";     // your network SSID (name)
//char pass[] = "wifivrlab1"; // your network password (use for WPA, or use as key for WEP)
char ssid[] = "Filips iPhone (2)";     // your network SSID (name)
char pass[] = "loggainnu"; // your network password (use for WPA, or use as key for WEP)

// To connect with SSL/TLS:
// 1) Change WiFiClient to WiFiSSLClient.
// 2) Change port value from 1883 to 8883.
// 3) Change broker value to a server with a known SSL/TLS root certificate
//    flashed in the WiFi module.

WiFiClient wifiClient;
MqttClient mqttClient(wifiClient);

const char broker[] = "broker.hivemq.com";
int port = 1883;
const char willTopic[] = "arduino/will";
const char inTopic[] = "mamn01/LOKI/android";
const char outTopic[] = "mamn01/LOKI/arduino";

const long interval = 10000;
unsigned long previousMillis = 0;

// Keeps track of x or y was the last sensor to go over a threshold
int previouslyForward = 0;
// Logic being that moving in a circle would create force in x axis then y then x again and so on.
int count = 0;

void setup()
{
  // Initialize serial and wait for port to open:
  Serial.begin(9600);
  while (!Serial)
  {
    ; // wait for serial port to connect. Needed for native USB port only
  }

  connect_to_wifi();

  connect_to_mqtt();

  subscribe_to_topic();

  //--------------------OUR PART

  setup_pins();
}

bool retained = false;
int qos = 1;
bool dup = false;

String payload;

int timestamp = millis();

typedef void (*FunctionPointer)();
FunctionPointer currentFunction = default_function;

void loop()
{
  // call poll() regularly to allow the library to receive MQTT messages and
  // send MQTT keep alives which avoids being disconnected by the broker
  mqttClient.poll();

  // to avoid having delays in loop, we'll use the strategy from BlinkWithoutDelay
  // see: File -> Examples -> 02.Digital -> BlinkWithoutDelay for more infoy

  (*currentFunction)();
}

void connect_to_wifi()
{
  // attempt to connect to WiFi network:
  Serial.print("Attempting to connect to WPA SSID: ");
  Serial.println(ssid);
  while (WiFi.begin(ssid, pass) != WL_CONNECTED)
  {
    // failed, retry
    Serial.print(".");
    delay(5000);
  }
  Serial.println("You're connected to the network");
  Serial.println();
}
void connect_to_mqtt()
{
  // You can provide a unique client ID, if not set the library uses Arduino-millis()
  // Each client must have a unique client ID
  // mqttClient.setId("clientId");

  // You can provide a username and password for authentication
  // mqttClient.setUsernamePassword("username", "password");

  // By default the library connects with the "clean session" flag set,
  // you can disable this behaviour by using
  // mqttClient.setCleanSession(false);

  // set a will message, used by the broker when the connection dies unexpectedly
  // you must know the size of the message beforehand, and it must be set before connecting
  String willPayload = "oh no!";
  bool willRetain = true;
  int willQos = 1;

  mqttClient.beginWill(willTopic, willPayload.length(), willRetain, willQos);
  mqttClient.print(willPayload);
  mqttClient.endWill();

  Serial.print("Attempting to connect to the MQTT broker: ");
  Serial.println(broker);

  if (!mqttClient.connect(broker, port))
  {
    Serial.print("MQTT connection failed! Error code = ");
    Serial.println(mqttClient.connectError());

    while (1)
      ;
  }

  Serial.println("You're connected to the MQTT broker!");
  Serial.println();
}
void subscribe_to_topic()
{
  // set the message receive callback
  mqttClient.onMessage(onMqttMessage);

  Serial.print("Subscribing to topic: ");
  Serial.println(inTopic);
  Serial.println();

  // subscribe to a topic
  // the second parameter sets the QoS of the subscription,
  // the the library supports subscribing at QoS 0, 1, or 2
  int subscribeQos = 1;

  mqttClient.subscribe(inTopic, subscribeQos);

  // topics can be unsubscribed using:
  // mqttClient.unsubscribe(inTopic);

  Serial.print("Waiting for messages on topic: ");
  Serial.println(inTopic);
  Serial.println();
}
void setup_pins()
{
  Serial.begin(9600);
  pinMode(Y_ACCS_WHISK, INPUT);
  pinMode(X_ACCS_WHISK, INPUT);
  pinMode(X_ACCS_FRY, INPUT);
  pinMode(LED_X, OUTPUT);
  pinMode(LED_Y, OUTPUT);
  Serial.println("we gucci");
}

void default_function()
{
  // do nothing
}
void whisk_batter()
{

  int y = analogRead(Y_ACCS_WHISK);
  int x = analogRead(X_ACCS_WHISK);
  int total = x + y;
  int ledSwapsInARow = 0;
  int lastLed = 0;

  // If x movement is detected
  if (x > 600)
  {
    // Serial.println("x is high. It is: " + xAccs);
    digitalWrite(LED_X, HIGH);
    payload = "x movement";
    Serial.print("Sending message to topic: ");
    Serial.println(outTopic);
    Serial.println(payload);
    mqttClient.beginMessage(outTopic, payload.length(), retained, qos, dup);
    mqttClient.print(payload);
    mqttClient.endMessage();
    if (lastLed == 10)
    {
      ledSwapsInARow++;
    }
    else
    {
      ledSwapsInARow = 0;
    }
    lastLed = 11;
  }
  else
  {
    digitalWrite(LED_X, LOW);
  }

  // If y movement is detected
  if (y > 600)
  {
    digitalWrite(LED_Y, HIGH);
    payload = "y movement";
    Serial.print("Sending message to topic: ");
    Serial.println(outTopic);
    Serial.println(payload);
    mqttClient.beginMessage(outTopic, payload.length(), retained, qos, dup);
    mqttClient.print(payload);
    mqttClient.endMessage();
    if (lastLed == 11)
    {
      ledSwapsInARow++;
    }
    else
    {
      ledSwapsInARow = 0;
    }
    lastLed = 10;
  }
  else
  {
    digitalWrite(LED_Y, LOW);
  }

  if (ledSwapsInARow > 8 && total < 1200 && total > 900)
  {
    payload = "circular movement";
    Serial.print("Sending message to topic: ");
    Serial.println(outTopic);
    Serial.println(payload);
    mqttClient.beginMessage(outTopic, payload.length(), retained, qos, dup);
    mqttClient.print(payload);
    mqttClient.endMessage();
  }
}
void fry_pancake()
{
  int x = analogRead(X_ACCS_FRY);
  // If x movement is detected



  if (x > 550)
  {
    // Serial.println("x is high. It is: " + xAccs);
    digitalWrite(LED_Y, LOW);
    digitalWrite(LED_X, HIGH);
    if (millis() - timestamp < 1000)
    {
      if (previouslyForward == 0)
      {
        count = count + 1;
      }
    }
    else
    {
      count = 0;
    }
    previouslyForward = 1;
    timestamp = millis();
  }

  if (x < 450)
  {
    // Serial.println("x is high. It is: " + xAccs);
    digitalWrite(LED_X, LOW);
    if (millis() - timestamp < 1000)
    {
      if (previouslyForward == 1)
      {
        count = count + 1;
      }
    }
    else
    {
      count = 0;
    }
    previouslyForward = 0;
    timestamp = millis();
  }

  if (count > 4)
  {
    payload = "they do be cookin tho";
    digitalWrite(LED_Y, HIGH);
    Serial.print("Sending message to topic: ");
    Serial.println(outTopic);
    Serial.println(payload);
    mqttClient.beginMessage(outTopic, payload.length(), retained, qos, dup);
    mqttClient.print(payload);
    mqttClient.endMessage();
    count = 0;
  }
}

void onMqttMessage(int messageSize, String &payload)
{
  Serial.print("new message");
  string payload = payload
  Serial.print(payload);

  if (payload == "whisk game started")
  {
    currentFunction = whisk_batter;
  }
  if (payload == "fry game started")
  {
    currentFunction = fry_pancake;
  }
  if (payload == "game ended")
  {
    if (payload == "game ended")
    {
      currentFunction = default_function;
    }

    // we received a message, print out the topic and contents
    Serial.print("Received a message with topic '");
    Serial.print(mqttClient.messageTopic());
    Serial.print("', duplicate = ");
    Serial.print(mqttClient.messageDup() ? "true" : "false");
    Serial.print(", QoS = ");
    Serial.print(mqttClient.messageQoS());
    Serial.print(", retained = ");
    Serial.print(mqttClient.messageRetain() ? "true" : "false");
    Serial.print("', length ");
    Serial.print(messageSize);
    Serial.println(" bytes:");

    // use the Stream interface to print the contents
    while (mqttClient.available())
    {
      Serial.print((char)mqttClient.read());
    }
    Serial.println();
  }
}
