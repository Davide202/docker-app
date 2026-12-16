Copia il JAR in una cartella dedicata, ad esempio /opt/demo-ubuntu/app.jar

Crea il servizio /etc/systemd/system/demo-ubuntu.service:ini
[Unit]
Description=Demo Ubuntu Spring Boot App
After=network.target

[Service]
User=www-data
ExecStart=/usr/bin/java -jar /opt/demo-ubuntu/app.jar
SuccessExitStatus=143
Restart=always
RestartSec=5

[Install]
WantedBy=multi-user.target

Attiva e controlla lo stato:bash
sudo systemctl daemon-reload
sudo systemctl enable --now demo-ubuntu
sudo systemctl status demo-ubuntu