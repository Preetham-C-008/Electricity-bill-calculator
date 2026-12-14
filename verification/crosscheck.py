"""Independent re-calculation (different method: loops unit by unit) used to cross-check the Java code."""
from decimal import Decimal as D, ROUND_HALF_UP

def r(x):
    return x.quantize(D("0.01"), rounding=ROUND_HALF_UP)

TARIFFS = {
    "DOMESTIC":   dict(slabs=[(100, "4.00"), (200, "5.50"), (300, "7.00"), (10**9, "8.50")],
                       fixed="60.00", fac="0.25", duty="5", minimum=None),
    "COMMERCIAL": dict(slabs=[(50, "7.00"), (200, "8.50"), (500, "10.00"), (10**9, "11.50")],
                       fixed="150.00", fac="0.40", duty="9", minimum="500.00"),
}

for name, t in TARIFFS.items():
    for units in range(0, 1001):
        energy = D(0)
        for unit_no in range(1, units + 1):            # price every single unit separately
            for upper, rate in t["slabs"]:
                if unit_no <= upper:
                    energy += D(rate)
                    break
        energy = r(energy)
        fixed = r(D(t["fixed"]))
        other = r(D(t["fac"]) * units) + r(energy * D(t["duty"]) / 100)
        subtotal = energy + fixed + other
        if t["minimum"] and subtotal < D(t["minimum"]):
            other += r(D(t["minimum"]) - subtotal)
        other = r(other)
        print(f"{name},{units},{energy},{fixed},{other},{energy + fixed + other}")
