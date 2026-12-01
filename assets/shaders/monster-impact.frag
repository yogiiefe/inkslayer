#ifdef GL_ES
precision mediump float;
#endif

varying vec2 v_uv;
uniform sampler2D u_texture;
uniform vec2 u_origin;
uniform float u_hit;
uniform float u_dissolve;

void main() {
    vec4 sprite = texture2D(u_texture, v_uv);
    vec2 local = floor(gl_FragCoord.xy) - u_origin;
    vec2 grain = floor(local / 2.0);
    float noise = mod(grain.x * 37.0 + grain.y * 17.0 + grain.x * grain.y * 11.0, 59.0) / 59.0;
    float threshold = .78 * clamp(1.0 - local.y / 90.0, 0.0, 1.0) + .22 * noise;
    if (u_dissolve > 0.0 && u_dissolve > threshold) discard;

    float lightness = dot(sprite.rgb, vec3(.30, .59, .11));
    vec3 red = mix(vec3(.42, .037, .10), vec3(1.0, .43, .36), lightness);
    vec3 color = mix(sprite.rgb, red, u_hit);
    if (u_dissolve > 0.0) {
        color = mix(color, vec3(.68, .51, .47) * (.60 + lightness * .67),
                    .82 * (1.0 - smoothstep(0.0, .23, threshold - u_dissolve)));
    }
    gl_FragColor = vec4(color, sprite.a);
}
