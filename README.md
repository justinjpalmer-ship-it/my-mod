# Money Tracker (Fabric, Minecraft 26.3)

Small box in the top-left of your screen:

    $12.40M
    ▲ +$1.20M this session

Green = you're up, red = you're down. Resets every time you join a server.

It reads the "Money" line from the sidebar scoreboard, so the scoreboard's
balance line must be switched on in the server's settings. It can only be as
exact as the scoreboard is (if it shows "$12.4M", that's what it knows).

Build: upload this folder to a GitHub repo, open Actions, download
`money-tracker-jar`. Put the jar + Fabric API in your `.minecraft/mods` folder.
