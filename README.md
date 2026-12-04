# Лаб 12 - B232270068 А.Баяржавхлан


```mermaid
stateDiagram-v2
    direction TB
    [*] --> IDLE : new GumballMachine(n)[n > 0]
    [*] --> SOLD_OUT : new GumballMachine(n) [n == 0]

    IDLE --> READY : insertCoin / hasCoin=true (true)
    IDLE --> IDLE : ejectCoin (false)
    IDLE --> IDLE : turnCrank (false)

    READY --> READY : insertCoin (false)
    READY --> IDLE : ejectCoin (true)
    READY --> IDLE : turnCrank [gumballs-1 > 0] (true)
    READY --> SOLD_OUT : turnCrank [gumballs-1 == 0] (true)

    SOLD_OUT --> SOLD_OUT : insertCoin (false)
    SOLD_OUT --> SOLD_OUT : ejectCoin (false)
    SOLD_OUT --> SOLD_OUT : turnCrank (false)

    IDLE --> IDLE : refill(n > 0) [gumballs += n] (true)
    READY --> READY : refill(n > 0) [gumballs += n] (true)
    SOLD_OUT --> IDLE : refill(n > 0) [gumballs += n] (true)

```