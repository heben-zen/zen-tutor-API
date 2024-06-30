# Use an official Node.js runtime as the base image
FROM node:22

# Set the working directory in the Docker image
WORKDIR /usr/src/app

# Copy package.json and package-lock.json into the image
COPY package*.json ./

# Install the application's dependencies inside the Docker image
RUN npm install

# Copy the rest of the application's code into the image
COPY . .

# Expose the port that the application runs on
EXPOSE 8081

# Define the command to start the application
CMD [ "node", "lesson_space_webrtc.js" ]