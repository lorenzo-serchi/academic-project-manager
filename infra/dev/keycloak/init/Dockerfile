FROM python:3.11.17-slim

ARG APP_UID=1001
ARG APP_GID=1001
RUN groupadd --gid ${APP_GID} appgroup \
 && useradd --uid ${APP_UID} --gid ${APP_GID} appuser

COPY requirements.txt ./
RUN pip install --no-cache-dir --upgrade pip \
  && pip install --no-cache-dir -r requirements.txt

RUN mkdir -p /app && \
    chown -R appuser:appgroup /app
COPY --chown=appuser:appgroup --chmod=400 users.csv /app/users.csv
COPY --chown=appuser:appgroup --chmod=500 seed-users.py /app/seed-users.py

USER appuser

ENTRYPOINT ["python3", "/app/seed-users.py"]