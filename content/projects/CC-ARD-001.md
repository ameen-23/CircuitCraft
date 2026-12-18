# Arduino UNO LED Blink

**ID:** CC-ARD-001  
**Category:** Arduino basics  
**Level:** Beginner  
**Build time:** 15–25 minutes  
**Purpose:** Make an external red LED turn on and off repeatedly using an Arduino UNO R3.

## What you will build

A red LED blinks once per second. The Arduino sets digital pin 8 HIGH for 500 ms, then LOW for 500 ms. A 220 Ω resistor limits LED current.

## Parts and quantities

| Part | Quantity | Price seen (INR) | Seller / source |
|---|---:|---:|---|
| Arduino UNO R3 compatible board with USB cable | 1 | ₹280 | [AM Electronics shop](https://amelectronics.in/shop/?filter_category=arduino%2Cbreadboard%2Cpotentiometers%2Cjumper-dupont-wires%2Cpower-supply%2Cdiodes%2Cmlcc%2Cled) |
| Red 5 mm LED | 1 | ₹1.80 | [AM Electronics – red LED](https://amelectronics.in/product/5mm-red-on-off-led/) |
| 220 Ω, ¼ W resistor | 1 | ₹2.00 | [AM Electronics – 220 Ω resistor](https://amelectronics.in/product/220%CF%89-220r-220e-1-4-watt-carbon-film-resistor-dip-1-pc-2/) |
| 400-point breadboard | 1 | ₹50 | [AM Electronics shop](https://amelectronics.in/shop/?filter_category=arduino%2Cbreadboard%2Cjumper-dupont-wires%2Cproximity-sensors%2Cbluetooth-modules%2Cusb-cables%2Climit-switch) |
| Male-to-male jumper wires | 2 | ₹15 for a 10-piece set | [AM Electronics shop](https://amelectronics.in/shop/?filter_category=arduino%2Cbreadboard%2Cpotentiometers%2Cjumper-dupont-wires%2Cpower-supply%2Cdiodes%2Cmlcc%2Cled) |

**Observed item-price subtotal:** approximately ₹348.80. This is not a delivered total: shipping, location, taxes where applicable, and live stock can change. Prices were checked on 18 Dec 2026; refresh each seller page before buying. Compatible-board price is for a clone, not an official Arduino board.

## Circuit diagram

Place the LED and resistor in series. The LED long leg is the anode (+); the short leg is the cathode (−).

```text
Arduino UNO D8 ──[ 220 Ω resistor ]── LED anode (+)
                                      LED cathode (−) ── Arduino GND
```

Breadboard connection map:
1. Connect UNO pin D8 to one end of the 220 Ω resistor.
2. Connect the resistor's other end to the same breadboard row as the LED long leg.
3. Put the LED short leg in a different row.
4. Connect that short-leg row to UNO GND.

## Arduino UNO code

Save as `CC_ARD_001_LED_Blink.ino` and upload using Arduino IDE.

```cpp
const byte LED_PIN = 8;

void setup() {
  pinMode(LED_PIN, OUTPUT);
}

void loop() {
  digitalWrite(LED_PIN, HIGH); // LED on
  delay(500);
  digitalWrite(LED_PIN, LOW);  // LED off
  delay(500);
}
```

## Build steps

1. Disconnect USB power before changing any wires.
2. Place the LED across the breadboard centre gap. Identify its long and short legs.
3. Connect D8 to a 220 Ω resistor.
4. Connect the resistor's free end to the LED long leg.
5. Connect the LED short leg to GND.
6. Check every connection against the diagram. Never connect the LED directly between D8 and GND without a current-limiting resistor.
7. Connect the UNO to your computer with its USB cable.
8. In Arduino IDE, select **Arduino Uno** and the correct serial port.
9. Paste the code, click Verify, then Upload.
10. The LED should turn on for half a second and off for half a second repeatedly.

## How the code works

- `LED_PIN` stores the digital pin number.
- `pinMode(..., OUTPUT)` configures D8 as an output.
- `digitalWrite(..., HIGH)` drives D8 high and lights the LED.
- `delay(500)` waits 500 milliseconds.
- `LOW` turns the LED off. The loop repeats forever.

## Test and expected result

The LED should blink at approximately 1 Hz: 0.5 seconds ON and 0.5 seconds OFF. If it stays on or off, check polarity, resistor placement, pin number, and selected board/port.

## Troubleshooting

- **LED never lights:** reverse the LED if its polarity is wrong; check D8 and GND.
- **LED always on:** confirm the code uploaded and that the LED is wired to D8, not 5V.
- **Upload fails:** select the correct board and port; for some CH340-compatible boards, install the appropriate USB-serial driver on the computer.
- **LED is very dim:** check that the resistor is 220 Ω, not 220 kΩ, and inspect breadboard row placement.

## Safety

Use only USB power from the UNO for this beginner circuit. Disconnect power before rewiring. Do not connect the LED directly to 5V or an output pin without a series resistor. Do not exceed the board's pin-current limits.

## Video tutorial

Embedded tutorial: [Getting Started with Arduino: The LED Blink Tutorial](https://www.youtube.com/watch?v=eHD_6CdTHKU)

Video embed URL: https://www.youtube.com/embed/eHD_6CdTHKU

## Content verification

- Arduino blink functions and pin behavior are standard Arduino API usage.
- Price entries are seller page observations, not guaranteed checkout totals.
- Video title and URL were located, but playback availability can vary by region/account.
- No Python code is needed for this microcontroller-only project.
