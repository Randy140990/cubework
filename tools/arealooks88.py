#!/usr/bin/env python3
"""
(0.88) John's 5 Dec 12:14: the SAFARI ZONE GATE at the end of ROUTE 48 ("Change those composters to be filled with
like the fruit and stuff as per"). His fourteen composters at its stalls (map 1.0.5, all at y 34) heaped with fruit
and produce (tools/produce88.py's models): his blocks stay composters, the mod draws what's in them. Next to each other,
each a different heap.

Called from tools/arealooks.py after the 0.79 rows.
"""

# (x, z, heap) for each composter: by the oak shelves at the top of the stalls, the two below them, the five by the
# planters, the two on the left by the barrels.
COMPOSTERS = [
    (-2667, 645, "apples"), (-2670, 646, "oranges"), (-2666, 646, "melons"), (-2671, 647, "berries"), (-2670, 648, "veg"),
    (-2670, 655, "greens"), (-2670, 656, "apples"),
    (-2669, 665, "oranges"), (-2663, 665, "berries"), (-2668, 666, "veg"), (-2664, 666, "greens"), (-2663, 666, "melons"),
    (-2688, 673, "apples"), (-2690, 675, "oranges"),
]


def round88(add):
    for x, z, kind in COMPOSTERS:
        add("prop", "composter", (x, z, x, z, "a composter of produce at the SAFARI ZONE GATE"), "produce_" + kind, ("34", "34"))
