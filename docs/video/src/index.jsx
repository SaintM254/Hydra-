import React from 'react';
import {Composition, registerRoot} from 'remotion';
import {HydraProduct} from './HydraProduct';

const Root = () => <Composition
  id="HydraProductVideo"
  component={HydraProduct}
  durationInFrames={540}
  fps={30}
  width={1080}
  height={1920}
/>;

registerRoot(Root);
