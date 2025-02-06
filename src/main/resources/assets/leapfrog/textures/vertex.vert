#version 330 core

in vec4 vertexPosition;  // Vertex position input
in vec2 texCoord;        // Texture coordinate input

out vec2 fragTexCoord;   // Texture coordinates passed to the fragment shader

uniform mat4 modelViewProjectionMatrix;  // Model-View-Projection matrix

void main(void) {
    fragTexCoord = texCoord;  // Pass the texture coordinates to the fragment shader
    gl_Position = modelViewProjectionMatrix * vertexPosition;  // Apply MVP matrix to position
}